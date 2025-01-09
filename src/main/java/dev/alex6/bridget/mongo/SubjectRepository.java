package dev.alex6.bridget.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface SubjectRepository extends ReactiveMongoRepository<Subject, String> {
    Mono<Subject> findByCodesContaining(String code);
    Flux<Subject> findAllByNameStartingWith(String name);
}
