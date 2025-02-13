package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.*;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;

    public SubjectController(SubjectRepository subjectRepository, CourseRepository courseRepository) {
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public Flux<Subject> getSubjects() {
        return subjectRepository.findAll();
    }

    @PostMapping
    public Mono<Subject> createSubject(@RequestBody Subject subject) {
        return subjectRepository.save(subject).then(synchronizeSubject(subject));
    }

    private Mono<Subject> synchronizeSubject(Subject subject) {
        if (subject.getKeywords().isEmpty()) return Mono.just(subject);
        return courseRepository.findAllBySubjectIdIsNull()
                .flatMap(course -> {
                    if (subject.isMatchingWithTitle(course.getName())) {
                        course.setSubjectId(subject.getId());
                        return courseRepository.save(course);
                    } else return Mono.empty();
                }).then(Mono.just(subject));

    }
}
