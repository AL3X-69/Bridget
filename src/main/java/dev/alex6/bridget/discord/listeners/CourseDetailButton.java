package dev.alex6.bridget.discord.listeners;

import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.core.spec.InteractionReplyEditSpec;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.ZoneOffset;

@Component
public class CourseDetailButton implements ButtonListener {
    private final CourseRepository courseRepository;

    public CourseDetailButton(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public boolean buttonMatches(String id) {
        return id.startsWith("course_detail_");
    }

    public static EmbedCreateSpec buildCourseDetailEmbed(Course course) {
        return EmbedCreateSpec.builder()
                .title(course.getName())
                .description("Id: " + course.getId() + "\nCours dispensé le <t:"
                        + course.getStartTime().toEpochSecond(ZoneOffset.UTC) + ":F>")
                .addField("Page notion", course.getPage() == null ? "Pas de page"
                        : String.format("[%s](https://notion.so/alex6/%s)", course.getName(), course.getPage()), true)
                .addField("Date d'écriture", course.getWrittenOn() == null ? "Pas encore rédigé"
                        : String.format("<t:%s>", course.getWrittenOn().toEpochSecond(ZoneOffset.UTC)), true)
                .addField("Révisions", "N/A", true)
                .build();
    }

    @Override
    public Mono<Void> handle(ButtonInteractionEvent event) {
        return event.deferReply()
                .withEphemeral(true)
                .then(courseRepository.findById(event.getCustomId().replace("course_detail_", "")))
                .flatMap(course -> event.editReply(
                        InteractionReplyEditSpec.builder()
                                .addEmbed(buildCourseDetailEmbed(course))
                                .addComponent(
                                        course.getPage() == null ? ActionRow.of(
                                                Button.primary("page_create_" + course.getId(), "Créer la page notion"),
                                                Button.secondary("page_link_" + course.getId(), "Lier une page notion"),
                                                Button.danger("page_disable_" + course.getId(), "Désactiver page"),
                                                Button.danger("page_remove_" + course.getId(), "Supprimer cours")
                                        ) : course.getWrittenOn() == null ? ActionRow.of(
                                                Button.primary("page_finish_" + course.getId(),
                                                        "Marquer la page comme rédigée")
                                        ) : ActionRow.of(Button.primary("refresh", "Refresh"))
                                ).build()
                )).then();
    }
}
