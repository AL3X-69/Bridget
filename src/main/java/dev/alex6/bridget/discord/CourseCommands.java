package dev.alex6.bridget.discord;

import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.mongo.Subject;
import dev.alex6.bridget.mongo.SubjectRepository;
import dev.alex6.bridget.util.DiscordUtils;
import dev.alex6.bridget.util.TextUtils;
import discord4j.core.event.domain.interaction.ChatInputAutoCompleteEvent;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.discordjson.json.ApplicationCommandOptionChoiceData;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;

@Component
public class CourseCommands implements SlashCommand, AutocompleteListener {
    private final CourseRepository courseRepository;
    private static final Logger logger = LoggerFactory.getLogger(CourseCommands.class);
    private final SubjectRepository subjectRepository;

    public CourseCommands(CourseRepository courseRepository, SubjectRepository subjectRepository) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public Mono<Void> handle(ChatInputInteractionEvent event) {
        ApplicationCommandInteractionOption subOption = event.getOptions().getFirst();
        String sub = subOption.getName();
        if (sub.equals("list")) {
            String ue = subOption.getOption("ue")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(ApplicationCommandInteractionOptionValue::asString)
                    .orElseThrow();

            return event.deferReply().then(subjectRepository.findByCodesContaining(ue)
                    .flatMapMany(courseRepository::findBySubject)
                    .filter(course -> course.getPage() != null)
                    .sort(Comparator.comparing(Course::getEndTime).reversed())
                    .map(course -> String.format("- [%s](https://notion.so/alex6/%s) (%s)",
                            course.getName(), course.getPage(), course.getId()))
                    .collect(Collectors.joining("\n"))
                    .flatMap(s -> event.editReply().withContentOrNull(s))
            ).then();
        } else if (sub.equals("add")) {
            String ue =
                    subOption.getOption("ue")
                            .flatMap(ApplicationCommandInteractionOption::getValue)
                            .map(ApplicationCommandInteractionOptionValue::asString)
                            .orElseThrow();
            String name = subOption.getOption("name")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(ApplicationCommandInteractionOptionValue::asString)
                    .orElseThrow();
            LocalDateTime start = subOption.getOption("start")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(value -> LocalDateTime.parse(value.asString(), DateTimeFormatter.ofPattern("dd/MM hh:mm"))
                            .withYear(LocalDateTime.now().getYear()))
                    .orElse(null);
            LocalDateTime end = subOption.getOption("end")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(value -> LocalDateTime.parse(value.asString(), DateTimeFormatter.ofPattern("dd/MM hh:mm"))
                            .withYear(LocalDateTime.now().getYear()))
                    .orElse(null);
            String eventToCopy = subOption.getOption("copy_dates_from")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(ApplicationCommandInteractionOptionValue::asString)
                    .orElse(null);

            if (eventToCopy == null && start == null) return event.reply()
                    .withContent(":x: start or copy_dates_from should be specified")
                    .withEphemeral(true);

            return subjectRepository.findByCodesContaining(ue)
                    .flatMap(subject -> {
                        if (eventToCopy == null) return Mono.just(new Course(
                                start,
                                end == null ? start.plusHours(2) : end,
                                "N/A",
                                DigestUtils.sha1Hex(String.valueOf(System.currentTimeMillis())).substring(0, 10),
                                subject,
                                name
                        ));
                        return courseRepository.findById(eventToCopy).map(course -> new Course(
                                course.getStartTime(),
                                course.getEndTime(),
                                course.getLocation(),
                                DigestUtils.sha1Hex(String.valueOf(System.currentTimeMillis())).substring(0, 10),
                                subject,
                                name
                        ));
                    }).flatMap(courseRepository::save)
                    .then(event.reply().withContent("Ok!").withEphemeral(true));
        }
        return Mono.empty();
    }

    @Override
    public ApplicationCommandRequest getRequest() {
        return ApplicationCommandRequest.builder()
                .name("courses")
                .description("Courses commands")
                .addOption(ApplicationCommandOptionData.builder()
                        .type(ApplicationCommandOption.Type.SUB_COMMAND.getValue())
                        .name("add")
                        .description("Add a course")
                        .addOption(ApplicationCommandOptionData.builder()
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .name("ue")
                                .description("UE")
                                .required(true)
                                .autocomplete(true)
                                .build()
                        ).addOption(ApplicationCommandOptionData.builder()
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .name("name")
                                .description("Course name")
                                .required(true)
                                .build()
                        ).addOption(ApplicationCommandOptionData.builder()
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .name("start")
                                .description("Course start dd/MM hh:mm")
                                .build()
                        ).addOption(ApplicationCommandOptionData.builder()
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .name("end")
                                .description("Course end dd/MM hh:mm")
                                .build()
                        ).addOption(ApplicationCommandOptionData.builder()
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .name("copy_dates_from")
                                .description("Copy dates from another event")
                                .autocomplete(true)
                                .build()
                        ).build()
                ).addOption(ApplicationCommandOptionData.builder()
                        .name("list")
                        .description("Courses list")
                        .type(ApplicationCommandOption.Type.SUB_COMMAND.getValue())
                        .addOption(ApplicationCommandOptionData.builder()
                                .name("ue")
                                .description("UE filter")
                                .type(ApplicationCommandOption.Type.STRING.getValue())
                                .required(true)
                                .autocomplete(true)
                                .build()
                        ).build()
                ).build();
    }

    @Override
    public boolean optionMatches(String id) {
        return id.equals("copy_dates_from");
    }

    @Override
    public Mono<Void> handle(ChatInputAutoCompleteEvent event) {
        String v = event.getFocusedOption().getValue()
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("");
        if (v.length() < 3) return event.respondWithSuggestions(Collections.emptyList());

        String name = event.getFocusedOption().getName();
        if (name.equals("ue")) return subjectRepository.findAllByNameStartingWith(v)
                .map(subject -> ApplicationCommandOptionChoiceData.builder()
                        .name(subject.getEmoji() + " - " + TextUtils.limitSize(subject.getName(), 20))
                        .value(subject.getCodes().getFirst())
                        .build())
                .cast(ApplicationCommandOptionChoiceData.class)
                .collectList()
                .flatMap(event::respondWithSuggestions);
        else if (name.equals("copy_dates_from")) return courseRepository.findAll()
                .filter(course -> course.getName().toUpperCase().contains(v.toUpperCase()))
                .map(course -> ApplicationCommandOptionChoiceData.builder()
                        .name(TextUtils.limitSize(course.getName(), 16) + " // " + course.getStartTime()
                                .format(DateTimeFormatter.ofPattern("dd/MM")))
                        .value(course.getId())
                        .build()
                )
                .cast(ApplicationCommandOptionChoiceData.class)
                .collectList()
                .flatMap(event::respondWithSuggestions);
        else return Mono.empty();
    }
}
