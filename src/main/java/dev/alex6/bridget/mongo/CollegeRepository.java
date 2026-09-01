package dev.alex6.bridget.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface CollegeRepository extends ReactiveMongoRepository<College, String> {
}
