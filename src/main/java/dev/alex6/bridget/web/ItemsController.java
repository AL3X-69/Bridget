package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.Item;
import dev.alex6.bridget.mongo.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.MappingIterator;
import tools.jackson.dataformat.csv.CsvMapper;
import tools.jackson.dataformat.csv.CsvSchema;

import java.io.IOException;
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
