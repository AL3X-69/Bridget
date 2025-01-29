package dev.alex6.bridget.discord.listeners;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import dev.alex6.bridget.ade.ADEService;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.mongo.Subject;
import dev.alex6.bridget.mongo.SubjectRepository;
import dev.alex6.bridget.util.DiscordUtils;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;
import discord4j.core.object.entity.Message;
import discord4j.core.object.entity.channel.GuildMessageChannel;
import discord4j.core.object.reaction.ReactionEmoji;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.rest.util.Color;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.text.Collator;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class ScheduledAnnouncements implements ButtonListener {
    private static final Logger logger = LoggerFactory.getLogger(ScheduledAnnouncements.class);

    private final Collator collator = Collator.getInstance();

    private final BridgetConfiguration configuration;
    private final GatewayDiscordClient client;
    private final ADEService adeService;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public ScheduledAnnouncements(BridgetConfiguration configuration, GatewayDiscordClient client,
                                  ADEService adeService, CourseRepository courseRepository,
                                  SubjectRepository subjectRepository) {
        this.configuration = configuration;
        this.client = client;
        this.adeService = adeService;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    private @NotNull EmbedCreateSpec buildDailyPlanning(@NotNull List<Course> courses) {
        List<Course> todayCourses = courses.stream()
                .filter(course -> LocalDate.from(course.getStartTime()).isEqual(LocalDate.now()))
                .toList();
        List<Course> lateCourses = courses.stream()
                .filter(course -> course.getEndTime().isBefore(LocalDateTime.now()) && !course.isWritten()
                        && course.getSubject() != null && !Objects.equals(course.getPage(), "NONE"))
                .limit(10)
                .toList();

        logger.debug("today: {}, late: {}", todayCourses.size(), lateCourses.size());
        StringBuilder description = new StringBuilder().append("__**Cours:**__\n");

        for (Course course : todayCourses)
            description.append("**")
                    .append(course.getName())
                    .append("**\n")
                    .append("> ⏲️ <t:")
                    .append(course.getStartTime().toEpochSecond(ZoneOffset.UTC))
                    .append(":t>-<t:")
                    .append(course.getEndTime().toEpochSecond(ZoneOffset.UTC))
                    .append(":t> (<t:")
                    .append(Duration.between(course.getStartTime(), course.getEndTime()).getSeconds() - 3600)
                    .append(":t>)\n")
                    .append("> 📍 ")
                    .append(course.getLocation())
                    .append("\n");

        StringBuilder lateCoursesField = new StringBuilder();
        for (Course course : lateCourses) {
            int lateness = LocalDate.now().getDayOfYear() - course.getEndTime().getDayOfYear();
            lateCoursesField.append(lateness <= 1 ? ":green_circle:" : lateness == 2 ? ":orange_circle:" :
                            lateness == 3 ? ":red_circle:" : ":rotating_light:")
                    .append(" **")
                    .append(course.getName())
                    .append("**: ")
                    .append(lateness)
                    .append(" jours de retard\n");
        }

        return EmbedCreateSpec.builder()
                .color(Color.BLUE)
                .title("Résumé du " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .description(description.toString())
                .addField("Cours a rédiger", lateCoursesField.toString(), true)
                .addField("Révisions", "TODO: implement", true)
                .footer("Mis a jour", null)
                .timestamp(Instant.now())
                .build();
    }

    private String getEmoteForCourse(String course) {
        collator.setStrength(Collator.PRIMARY);
        for (Map.Entry<String, String> entry : configuration.getEmotes().entrySet()) {
            if (collator.compare(course, entry.getKey()) == 0) return entry.getValue();
        }
        throw new IllegalArgumentException("Unknown course " + course);
    }

    private @NotNull List<ActionRow> buildDailyPlanningButtons(@NotNull List<Course> courses) {
        List<Course> todayCourses = courses.stream()
                .filter(course -> LocalDate.from(course.getStartTime()).isEqual(LocalDate.now()))
                .toList();
        List<Course> lateCourses = courses.stream()
                .filter(course -> course.getEndTime().isBefore(LocalDateTime.now()) && !course.isWritten()
                        && !Objects.equals(course.getPage(), "NONE"))
                .limit(10)
                .toList();

        List<ActionRow> rows = new LinkedList<>();
        List<Button> todayCoursesButtons = new LinkedList<>();
        for (Course course : todayCourses) {
            todayCoursesButtons.add(Button.primary((course.getSubject() == null ? "subject_query_" : "course_detail_")
                                    + course.getId(), ReactionEmoji.unicode(course.getSubject().getEmoji()),
                            course.getName())
                    .disabled(Objects.equals(course.getPage(), "NONE")));
        }

        List<Button> lateCoursesButtons = new LinkedList<>();
        for (Course course : lateCourses) {
            if (todayCourses.stream().noneMatch(c -> c.getId().equals(course.getId())))
                lateCoursesButtons.add(Button.primary(
                        (course.getSubject() == null ? "subject_query_" : "course_detail_") + course.getId(),
                        ReactionEmoji.unicode(course.getSubject() == null ? "❓" : course.getSubject().getEmoji()),
                        course.getName()
                ));
        }

        rows.add(ActionRow.of(
                Button.primary("dp_refresh", ReactionEmoji.unicode("\uD83D\uDD04"), "Actualiser")
                //Button.primary("dp_add", ReactionEmoji.unicode("➕"), "Ajouter un cours")
        ));
        rows.addAll(DiscordUtils.buildRowsForComponent(todayCoursesButtons));
        rows.addAll(DiscordUtils.buildRowsForComponent(lateCoursesButtons));

        return rows;
    }

    private @NotNull Flux<Course> synchronizeCourses() {
        return subjectRepository.findAll().collectList().flatMapMany(subjects ->
                adeService.getCalendar().flatMapIterable(calendar -> {
                    List<VEvent> events = new LinkedList<>();
                    for (CalendarComponent component : calendar.getComponents()) {
                        if (component instanceof VEvent event) events.add(event);
                    }
                    return events;
                }).filter(vEvent -> vEvent.getDateTimeStart().map(start ->
                        LocalDate.from(start.getDate()).isBefore(LocalDate.of(2024, 12, 20))).orElse(true)
                ).flatMap(e -> {
                    Subject subject = null;
                    for (Subject s : subjects) {
                        if (s.isMatchingWithTitle(e.getName())) {
                            subject = s;
                            break;
                        }
                    }
                    Course course = Course.fromVEvent(e, subject);
                    return courseRepository.findById(course.getId()).switchIfEmpty(courseRepository.save(course));
                })
        );
    }

    public Mono<Message> sendDailyPlanning() {
        return courseRepository.findAll()
                .sort(Comparator.comparing(Course::getStartTime))
                .collectList()
                .map(courses -> {
                    courses.sort(Comparator.comparing(Course::getStartTime));
                    return courses;
                })
                .flatMap(courses -> client
                        .getChannelById(Snowflake.of(configuration.getDiscord().getChannel()))
                        .ofType(GuildMessageChannel.class)
                        .flatMap(ch -> ch
                                .createMessage(buildDailyPlanning(courses))
                                .withComponents(buildDailyPlanningButtons(courses))
                        )
                );
    }

    @Scheduled(cron = "0 30 7 * * MON-FRI")
    public void dailyPlanningTask() {
        sendDailyPlanning().subscribe(
                msg -> logger.info("Sent daily planning (message id: {})", msg.getId()),
                err -> logger.error("Error while sending daily planning", err)
        );
    }

    @Scheduled(cron = "0 */1 * * * *")
    public void calendarSync() {
        synchronizeCourses()
                .doOnComplete(() -> logger.info("Synchronized calendar"))
                .doOnError(throwable -> logger.error("Error while synchronizing calendar", throwable))
                .subscribe();
    }

    @Override
    public boolean buttonMatches(String id) {
        return id.startsWith("dp_");
    }

    @Override
    public Mono<Void> handle(ButtonInteractionEvent event) {
        String action = event.getCustomId().replace("dp_", "");
        if (action.equals("refresh")) return event.deferEdit().then(
                courseRepository.findAll()
                        .sort(Comparator.comparing(Course::getStartTime))
                        .collectList()
                        .flatMap(courses -> {
                            courses.sort(Comparator.comparing(Course::getStartTime));
                            return event.editReply()
                                    .withEmbeds(buildDailyPlanning(courses))
                                    .withComponentsOrNull(buildDailyPlanningButtons(courses));
                        })
        ).then();
        else if (action.equals("add")) {

        }
        return Mono.empty();
    }
}
