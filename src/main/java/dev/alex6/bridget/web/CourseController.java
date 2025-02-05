package dev.alex6.bridget.web;

import dev.alex6.bridget.ade.ADEService;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;
    private final ADEService adeService;

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);

    public CourseController(CourseRepository courseRepository, ADEService adeService) {
        this.courseRepository = courseRepository;
        this.adeService = adeService;
    }

    @GetMapping
    public Flux<Course> getCourses() {
        return courseRepository.findAll();
    }

    @Scheduled(cron = "0 */1 * * * *")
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
