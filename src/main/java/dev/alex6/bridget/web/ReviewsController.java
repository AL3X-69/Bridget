package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.Item;
import dev.alex6.bridget.mongo.ItemRepository;
import dev.alex6.bridget.mongo.ItemReview;
import dev.alex6.bridget.mongo.ItemReviewRepository;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reviews")
public class ReviewsController {
    private final ItemReviewRepository itemReviewRepository;
    private final ItemRepository itemRepository;

    public ReviewsController(ItemReviewRepository itemReviewRepository, ItemRepository itemRepository) {
        this.itemReviewRepository = itemReviewRepository;
        this.itemRepository = itemRepository;
    }

    @GetMapping
    public Flux<ItemReview> getAllReviews() {
        return itemReviewRepository.findAll();
    }

    private Flux<Item> getReviewsBetween(LocalDate start, LocalDate end) {
        return itemRepository.findByNextReviewBetween(start, end);
    }

    @GetMapping("/upcoming")
    public Flux<Item> getUpcomingReviews(@RequestParam(required = false) String start, @RequestParam(required = false) String end) {
        LocalDate startDate = start == null ? LocalDate.now() : LocalDate.parse(start);
        LocalDate endDate = end == null ? LocalDate.now().plusDays(7) : LocalDate.parse(end);
        return getReviewsBetween(startDate, endDate);
    }

    @GetMapping("/today")
    public Flux<Item> getPlannedReviews(@RequestParam(required = false) String date) {
        LocalDate d = date == null ? LocalDate.now() : LocalDate.parse(date);
        return getReviewsBetween(LocalDate.EPOCH, d);
    }
}
