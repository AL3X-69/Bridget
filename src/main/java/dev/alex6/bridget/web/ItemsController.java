package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.Item;
import dev.alex6.bridget.mongo.ItemRepository;
import dev.alex6.bridget.web.errors.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.MappingIterator;
import tools.jackson.dataformat.csv.CsvMapper;
import tools.jackson.dataformat.csv.CsvSchema;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static dev.alex6.bridget.mongo.MongoUtils.eq;
import static dev.alex6.bridget.mongo.MongoUtils.set;

@RestController
@RequestMapping("/api/items")
public class ItemsController {
    private static final Logger log = LoggerFactory.getLogger(ItemsController.class);
    private final ItemRepository itemRepository;
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final CsvMapper mapper = new CsvMapper();
    private boolean synced = false;

    public ItemsController(ItemRepository itemRepository, ReactiveMongoTemplate reactiveMongoTemplate) {
        this.itemRepository = itemRepository;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @GetMapping
    public Flux<Item> getItems() {
        return itemRepository.findAll();
    }

    @PatchMapping("/{n}/colleges")
    public Mono<Item> updateItem(@PathVariable("n") int n, @RequestBody List<String> colleges) {
        return reactiveMongoTemplate.update(Item.class)
                .matching(Criteria.where("number").is(n))
                .apply(Update.update("linkedColleges", colleges).set("mainCollege", colleges.getFirst()))
                .findAndModify();
    }

    @PatchMapping("/{n}/seen")
    public Mono<Item> markItemSeen(@PathVariable("n") int n, @RequestBody SeenPatchBody body) {
        LocalDate date = LocalDate.now();
        Item.Difficulty difficulty = Item.Difficulty.valueOf(body.difficulty);

        if (!body.date.isEmpty()) date = LocalDate.parse(body.date);
        if (date.isAfter(LocalDate.now()))
            return Mono.error(new BadRequestException("The date must be in the past or today"));

        LocalDate nextReview = LocalDate.now().plusDays(difficulty.getInitialInterval());

        return reactiveMongoTemplate.update(Item.class)
                .matching(Criteria.where("number").is(n))
                .apply(Update.update("seen", date).set("difficulty", difficulty).set("nextReview", nextReview))
                .findAndModify();
    }


    @PatchMapping("/{n}/schedule")
    public Mono<Item> scheduleItem(@PathVariable("n") int n, @RequestBody SeenPatchBody body) {
        LocalDate date = LocalDate.parse(body.date);

        if (date.isBefore(LocalDate.now()))
            return Mono.error(new BadRequestException("The date must be in the future or today"));

        return reactiveMongoTemplate.update(Item.class)
                .matching(Criteria.where("number").is(n))
                .apply(Update.update("scheduledDate", date))
                .findAndModify();
    }

    @PatchMapping("/{n}/qcm")
    public Mono<Item> setInitialQcmDate(@PathVariable("n") int n, @RequestBody SeenPatchBody body) {
        LocalDate date = LocalDate.now();

        if (!body.date.isEmpty()) date = LocalDate.parse(body.date);
        if (date.isAfter(LocalDate.now()))
            return Mono.error(new BadRequestException("The date must be in the past or today"));

        return reactiveMongoTemplate.update(Item.class)
                .matching(Criteria.where("number").is(n))
                .apply(Update.update("initialQcmDone", date))
                .findAndModify();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void syncItems() throws IOException {
        if (synced) return;
        synced = true;
        // Load csv file
        Resource res = new ClassPathResource("items.csv");
        CsvSchema schema = CsvSchema.emptySchema().withHeader();
        List<Mono<Void>> monos = new ArrayList<>();

        try (MappingIterator<CsvItem> items = mapper
                .readerFor(CsvItem.class)
                .with(schema)
                .readValues(res.getInputStream())) {
            while (items.hasNext()) {
                CsvItem item = items.next();
                monos.add(reactiveMongoTemplate.upsert(
                        eq("number", item.id),
                        set("title", item.title),
                        Item.class
                ).then());
            }
        }

        Flux.merge(monos)
                .parallel()
                .doOnError(e -> log.error("Encountered error while syncing items", e))
                .then()
                .doOnTerminate(() -> log.info("Item sync completed"))
                .subscribe();
    }

    public record SeenPatchBody(String date, String difficulty) {}

    private static class CsvItem {
        private int id;
        private String title;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}
