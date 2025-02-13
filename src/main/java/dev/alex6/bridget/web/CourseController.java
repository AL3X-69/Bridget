package dev.alex6.bridget.web;

import dev.alex6.bridget.ade.ADEService;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseImpl;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.mongo.CourseService;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;
    private final ADEService adeService;

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final CourseService courseService;

    public CourseController(CourseRepository courseRepository, ADEService adeService, ReactiveMongoTemplate reactiveMongoTemplate, CourseService courseService) {
        this.courseRepository = courseRepository;
        this.adeService = adeService;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
        this.courseService = courseService;
    }

    @GetMapping
    public Flux<CourseImpl> getCourses() {
        return courseService.getAllFromSessionStart();
    }

    @PatchMapping("/{id}")
    public Mono<CourseImpl> updateCourse(@PathVariable String id, @RequestBody Map<String, Object> updates) {
        Query query = new Query(Criteria.where("id").is(id));
        Update update = new Update();
        updates.forEach(update::set);
        return reactiveMongoTemplate.findAndModify(query, update, Course.class).flatMap(courseService::toCourseImpl);
    }

    @Scheduled(cron = "0 */5 * * * *")
    public void calendarSync() {
        synchronizeCourses()
                .doOnComplete(() -> logger.info("Synchronized calendar"))
                .doOnError(throwable -> logger.error("Error while synchronizing calendar", throwable))
                .subscribe();
    }

    private @NotNull Flux<Course> synchronizeCourses() {
        return adeService.getCalendar().flatMapIterable(calendar -> {
            List<VEvent> events = new LinkedList<>();
            for (CalendarComponent component : calendar.getComponents()) {
                if (component instanceof VEvent event) events.add(event);
            }
            return events;
        }).flatMap(e -> {
            Course course = Course.fromVEvent(e);
            return courseRepository.findById(course.getId()).switchIfEmpty(courseRepository.save(course));
        });
    }
}
