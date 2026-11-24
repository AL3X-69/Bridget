package dev.alex6.bridget.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public interface CourseRepository extends ReactiveMongoRepository<Course, String> {
    Flux<Course> findAllBySubjectIdIsNull();
    Flux<Course> findAllByEndTimeAfter(LocalDateTime time);
    Flux<Course> findByStartTimeBetween(LocalDateTime startTimeStart, LocalDateTime startTimeEnd);
}
