package dev.alex6.bridget.discord.commands;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import dev.alex6.bridget.discord.DiscordComponent;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.mongo.Item;
import dev.alex6.bridget.mongo.ItemRepository;
import dev.alex6.bridget.util.DiscordUtils;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.entity.User;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.discordjson.json.ApplicationCommandRequest;
import discord4j.rest.util.Color;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@DiscordComponent
public class TodayCommand implements SlashCommand {
    private static final Logger logger = LoggerFactory.getLogger(TodayCommand.class);
    private final ItemRepository itemRepository;
    private final CourseRepository courseRepository;
    private final BridgetConfiguration configuration;
    private final GatewayDiscordClient client;

    public TodayCommand(ItemRepository itemRepository, CourseRepository courseRepository, BridgetConfiguration configuration, GatewayDiscordClient client) {
        this.itemRepository = itemRepository;
        this.courseRepository = courseRepository;
        this.configuration = configuration;
        this.client = client;
    }

    private record TodaySchedule(
            List<Item> scheduledToday,
            List<Item> waitingQcm,
            List<Item> waitingReview,
            List<Course> planning
    ) {
    }

    private @NonNull Mono<TodaySchedule> getTodaySchedule() {
        return Mono.defer(() -> {
            LocalDate today = LocalDate.now();
            LocalDateTime start = today.atStartOfDay();
            LocalDateTime end = today.plusDays(1).atStartOfDay();

            Mono<List<Item>> items = itemRepository.findAll().collectList();
            Mono<List<Course>> courses = courseRepository.findByStartTimeBetween(start, end).collectList();

            return Mono.zip(items, courses, (all, todayCourses) -> new TodaySchedule(
                    all.stream().filter(i -> i.getSeen() == null && i.getScheduledDate() != null
                            && !i.getScheduledDate().isAfter(today)).toList(),
                    all.stream().filter(i -> i.getSeen() != null && i.getInitialQcmDone() == null).toList(),
                    all.stream().filter(i -> i.getNextReview() != null && !i.getNextReview().isAfter(today)).toList(),
                    todayCourses
            ));
        });
    }

    private @NonNull EmbedCreateSpec buildScheduleEmbed(@NonNull TodaySchedule schedule) {
        return EmbedCreateSpec.builder()
                .color(Color.of("#A4DDED"))
                .title("Today Schedule")
                .url("https://bridget.alex6.dev")
                .thumbnail("https://files.alex6.dev/unlisted/assets/bridget/bridget-guilty-gear.gif")
                .description(String.format(
                        "> :fire: Examen final %s.\n> :skull: Décès %s",
                        DiscordUtils.getTimestamp(Instant.parse("2027-01-26T07:00:00.00Z"), "R"),
                        DiscordUtils.getTimestamp(Instant.parse("2028-10-16T06:00:00.00Z"), "R")
                )).addField(
                        "Items prévu en 1ere lecture aujourd'hui",
                        schedule.scheduledToday.stream()
                                .map(i -> String.format("[%d] %.50s", i.getNumber(), i.getTitle()))
                                .collect(Collectors.joining("\n")),
                        false
                ).addField(
                        "Items en attente des QCMs",
                        schedule.waitingQcm.stream()
                                .map(i -> String.format("[%d] %.50s", i.getNumber(), i.getTitle()))
                                .collect(Collectors.joining("\n")),
                        false
                ).addField(
                        "Items prévu en révision",
                        schedule.waitingReview.stream()
                                .map(i -> String.format("[%d] %.50s", i.getNumber(), i.getTitle()))
                                .collect(Collectors.joining("\n")),
                        false
                ).addField(
                        "Cours prévus aujourd'hui",
                        schedule.planning.stream()
                                .map(c -> String.format("%.50s (%s)", c.getName(), c.getLocation()))
                                .collect(Collectors.joining("\n")),
                        false
                ).timestamp(Instant.now())
                .build();
    }

    @Override
    public Mono<Void> handle(@NonNull ChatInputInteractionEvent event) {
        return event.deferReply()
                .then(getTodaySchedule())
                .flatMap(schedule -> event.editReply().withEmbeds(buildScheduleEmbed(schedule)))
                .onErrorResume(e -> {
                    logger.error("Cannot fetch schedule", e);
                    return event.editReply("Unexpected error while fetching the schedule.");
                })
                .then();
    }

    @Override
    public ApplicationCommandRequest getRequest() {
        return ApplicationCommandRequest.builder()
                .name("today")
                .description("Get today schedule")
                .build();
    }

    @Scheduled(cron = "0 0 7 * * *")
    public void sendSchedule() {
        getTodaySchedule().flatMap(schedule -> client.getUserById(Snowflake.of(configuration.getDiscord().getUser()))
                .flatMap(User::getPrivateChannel)
                .flatMap(ch -> ch.createMessage("Rise and shine Mr Freeman, Rise and shine...")
                        .withEmbeds(buildScheduleEmbed(schedule)))
        ).subscribe();
    }
}
