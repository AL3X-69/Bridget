package dev.alex6.bridget.web;

import dev.alex6.bridget.ade.ADEService;
import dev.alex6.bridget.configuration.BridgetConfiguration;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseImpl;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.mongo.CourseService;
import dev.alex6.bridget.notion.NotionPageRequests;
import dev.alex6.bridget.notion.entities.Page;
import dev.alex6.bridget.notion.entities.PageProperty;
import dev.alex6.bridget.notion.entities.Parent;
import dev.alex6.bridget.notion.entities.blocks.RichText;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;
    private final ADEService adeService;

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final CourseService courseService;
    private final NotionPageRequests pageRequests;
    private final BridgetConfiguration configuration;

    public CourseController(CourseRepository courseRepository,
                            ADEService adeService,
                            ReactiveMongoTemplate reactiveMongoTemplate,
                            CourseService courseService,
                            WebClient notionWebClient, BridgetConfiguration configuration) {
        this.courseRepository = courseRepository;
        this.adeService = adeService;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
        this.courseService = courseService;
        this.pageRequests = new NotionPageRequests(notionWebClient);
        this.configuration = configuration;
    }

    @GetMapping
    public Flux<CourseImpl> getCourses() {
        return courseService.getAllFromSessionStart();
    }

    @PatchMapping("/{id}")
    public Mono<CourseImpl> updateCourse(@PathVariable("id") String id, @RequestBody Map<String, Object> updates) {
        logger.info("{}", updates);
        Query query = new Query(Criteria.where("id").is(id));
        Update update = new Update();
        updates.forEach(update::set);
        Function<CourseImpl, Mono<CourseImpl>> next = Mono::just;
        if (updates.containsKey("name")) {
            PageProperty titleProperty = new PageProperty();
            titleProperty.setTitle(RichText.createSimple((String) updates.get("name")));
            next = course -> {
                if (course.getPage() != null) return pageRequests
                        .updatePageProperties(course.getPage(), Collections.singletonMap("title", titleProperty))
                        .then(Mono.just(course));
                return Mono.just(course);
            };
        }
        return reactiveMongoTemplate.findAndModify(query, update, Course.class)
                .flatMap(courseService::toCourseImpl)
                .flatMap(next);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> deleteCourse(@PathVariable("id") String id) {
        return courseRepository.deleteById(id);
    }

    @PostMapping("/{id}/link")
    public Mono<CourseImpl> linkCourse(@PathVariable("id") String id, @RequestParam String page) {
        if (page == null)
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing page parameter"));
        return courseRepository.findById(id).flatMap(c -> {
            c.setPage(page);
            return courseRepository.save(c);
        }).flatMap(courseService::toCourseImpl);
    }

    @PostMapping("/{id}/close")
    public Mono<CourseImpl> closeCourse(@PathVariable("id") String id) {
        return courseRepository.findById(id).flatMap(course -> pageRequests.getPage(course.getPage())
                        .map(page -> {
                            course.setWritten(true);
                            course.setWrittenOn(LocalDateTime.now());
                            course.setName(
                                    page.getParent().getType() == Parent.ParentType.PAGE_ID ?
                                            page.getProperties().get("title").getTitle().getFirst().getPlainText()
                                            : page.getProperties().get("Nom").getTitle().getFirst().getPlainText()
                            );
                            return course;
                        })).flatMap(courseRepository::save)
                .flatMap(courseService::toCourseImpl);
    }

    @PostMapping("/{id}/split")
    public Flux<CourseImpl> splitCourse(@PathVariable("id") String id, @RequestBody Map<String, Object> body) {
        return courseService.getById(id).flatMapMany(course -> {
            List<Course> newCourses = new LinkedList<>();
            int n = (int) body.get("n");
            for (int i = 0; i < n - 1; i++)
                newCourses.add(new Course(
                        course.getStartTime(),
                        course.getEndTime(),
                        course.getLocation(),
                        DigestUtils.sha1Hex(String.valueOf(System.currentTimeMillis() + i)).substring(0, 10),
                        course.getSubject().getId(),
                        course.getName()
                ));
            return Flux.concat(
                    Flux.just(course),
                    courseRepository.saveAll(newCourses).flatMap(courseService::toCourseImpl)
            );
        });
    }

    @PostMapping("/{id}/create")
    public Mono<CourseImpl> createCourse(@PathVariable("id") String id) {
        return courseRepository.findById(id)
                .flatMap(courseService::toCourseImpl)
                .flatMap(course -> {
                    Page page = new Page();
                    page.setParent(Parent.page(course.getSubject().getPage()));
                    PageProperty titleProperty = new PageProperty();
                    titleProperty.setTitle(RichText.createSimple(course.getName()));
                    page.setProperties(Collections.singletonMap("title", titleProperty));
                    return pageRequests.createPage(page).flatMap(createdPage -> {
                        String pageId = createdPage.getId().replace("-", "");
                        course.setPage(pageId);
                        return reactiveMongoTemplate.updateFirst(
                                new Query(Criteria.where("id").is(id)),
                                new Update().set("page", pageId),
                                Course.class
                        );
                    }).then(Mono.just(course));
                });
    }

    @GetMapping("/direct")
    public Flux<SimpleCourse> getDirect(@RequestParam(defaultValue = "") String s,
                                        @RequestParam(defaultValue = "") String e,
                                        @RequestParam(defaultValue = "0") int l) {
        LocalDateTime start = s.isEmpty() ? LocalDate.now().atStartOfDay() : LocalDateTime.parse(s);
        LocalDateTime end = switch (e.toLowerCase()) {
            case "" -> LocalDateTime.of(2027, 8, 1, 0, 0);
            case "today" -> LocalDate.now()
                    .plusDays(1)
                    .atStartOfDay();
            default -> LocalDateTime.parse(e);
        };

        Flux<SimpleCourse> r = adeService.getCalendar().flatMapIterable(calendar -> {
                    List<VEvent> events = new LinkedList<>();
                    for (CalendarComponent component : calendar.getComponents()) {
                        if (component instanceof VEvent event) events.add(event);
                    }
                    return events;
                }).map(vEvent -> new SimpleCourse(
                        vEvent.getSummary().getValue(),
                        vEvent.getLocation().getValue(),
                        LocalDateTime.from(vEvent.getDateTimeStart().getDate()),
                        LocalDateTime.from(vEvent.getDateTimeEnd().getDate())
                )).filter(c -> c.end.isAfter(start) && c.start.isBefore(end))
                .sort(Comparator.comparing(SimpleCourse::start));
        if (l > 0) r = r.take(l);
        return r;
    }

    @Scheduled(cron = "0 */5 * * * *") // TODO: rework course system for items linking
    public void calendarSync() {
        if (!configuration.isAdeEnabled()) return;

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

    public record SimpleCourse(String name, String location, LocalDateTime start, LocalDateTime end) {
    }
}
