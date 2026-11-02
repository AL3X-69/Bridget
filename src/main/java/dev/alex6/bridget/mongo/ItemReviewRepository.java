package dev.alex6.bridget.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface ItemReviewRepository extends ReactiveMongoRepository<ItemReview, String> {
    Flux<ItemReview> findAllByItemId(String itemId);
}
