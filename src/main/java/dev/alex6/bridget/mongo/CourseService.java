package dev.alex6.bridget.mongo;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final BridgetConfiguration bridgetConfiguration;

    public CourseService(CourseRepository courseRepository, SubjectRepository subjectRepository, BridgetConfiguration bridgetConfiguration) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.bridgetConfiguration = bridgetConfiguration;
    }

    public Mono<CourseImpl> toCourseImpl(@NotNull Course course) {
        if (course.getSubjectId() != null) return subjectRepository.findById(course.getSubjectId())
                .map(s -> CourseImpl.fromCourse(course, s));
        return Mono.just(CourseImpl.fromCourse(course, null));
    }

    public Flux<CourseImpl> getAll() {
        return courseRepository.findAll().flatMap(this::toCourseImpl);
    }

    public Flux<CourseImpl> getAllFromSessionStart() {
        return courseRepository.findAllByEndTimeAfter(bridgetConfiguration.getSessionStart().atTime(0, 0))
                .flatMap(this::toCourseImpl);
    }

    public Mono<CourseImpl> getById(@NotNull String id) {
        return courseRepository.findById(id).flatMap(this::toCourseImpl);
    }
}
