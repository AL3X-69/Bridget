package dev.alex6.bridget.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

import java.time.LocalDate;

public interface ItemRepository extends ReactiveMongoRepository<Item, String> {
    Flux<Item> findByNumber(int number);
    Flux<Item> findByNextReviewBetween(LocalDate nextReviewStart, LocalDate nextReviewEnd);
}
