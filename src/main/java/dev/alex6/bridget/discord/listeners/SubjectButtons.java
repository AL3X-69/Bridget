package dev.alex6.bridget.discord.listeners;

import dev.alex6.bridget.mongo.Subject;
import dev.alex6.bridget.mongo.SubjectRepository;
import dev.alex6.bridget.util.TextUtils;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.event.domain.interaction.ModalSubmitInteractionEvent;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;
import discord4j.core.object.component.SelectMenu;
import discord4j.core.object.component.TextInput;
import discord4j.core.object.reaction.ReactionEmoji;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.rest.util.Color;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class SubjectButtons implements ButtonListener, ModalListener {
    private final SubjectRepository subjectRepository;

    public SubjectButtons(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Override
    public boolean buttonMatches(String id) {
        return id.startsWith("subject_");
    }

    @Override
    public Mono<Void> handle(ButtonInteractionEvent event) {
        String[] parts = event.getCustomId().split("_");
        String action = parts[1];
        String p = parts.length >= 3 ? parts[2] : null;
        if (Objects.equals(action, "query")) return event.deferReply()
                .thenMany(subjectRepository.findAll())
                .map(subject -> SelectMenu.Option.of(subject.getName(), subject.getId())
                        .withEmoji(ReactionEmoji.unicode(subject.getEmoji())))
                .collectList()
                .flatMap(options -> event.editReply()
                        .withEmbeds(
                                EmbedCreateSpec.builder()
                                        .description("Failed to auto-assign subject, please choose the one to " +
                                                "manually assign :")
                                        .color(Color.BLUE)
                                        .build()
                        ).withComponents(
                                ActionRow.of(
                                        SelectMenu.of("subject_list", options)
                                ),
                                ActionRow.of(
                                        Button.secondary("delete", ReactionEmoji.unicode("❌")),
                                        Button.secondary("subject_new", ReactionEmoji.unicode("➕")),
                                        Button.primary("subject_set", ReactionEmoji.unicode("✅")).disabled()
                                )
                        )
                ).then();
        else if (action.equals(("new"))) return event.presentModal("Create a new subject", "subject_modal", List.of(
                ActionRow.of(TextInput.small("name", "Name")),
                ActionRow.of(TextInput.small("page", "Page notion")),
                ActionRow.of(TextInput.small("emoji", "Emoji")),
                ActionRow.of(TextInput.small("color", "Color"))
        ));
        return Mono.error(new IllegalArgumentException("Invalid action: " + action));
    }

    @Override
    public boolean modalMatches(String id) {
        return id.equals("subject_modal");
    }

    @Override
    public Mono<Void> handle(ModalSubmitInteractionEvent event) {
        List<TextInput> components = event.getComponents(TextInput.class);
        String name = components.getFirst().getValue().orElse(null);
        String page = components.get(1).getValue().orElse(null);
        String emoji = components.get(2).getValue().orElse(null);
        String color = components.get(3).getValue().orElse(null);
        if (name != null && page != null && emoji != null && color != null) {
            Subject subject;
            try {
                subject = new Subject(
                        null,
                        name,
                        dev.alex6.bridget.notion.entities.Color.valueOf(color),
                        emoji,
                        page,
                        Collections.emptyList()
                );
            } catch (IllegalArgumentException e) {
                return Mono.error(new IllegalArgumentException("Invalid color: " + color));
            }
            // TODO: implement
            return Mono.empty();
        }
        return Mono.error(new IllegalArgumentException("All fields are required"));
    }
}
