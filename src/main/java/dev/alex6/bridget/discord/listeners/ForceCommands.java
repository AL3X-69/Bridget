package dev.alex6.bridget.discord.listeners;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.core.spec.InteractionApplicationCommandCallbackReplyMono;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ForceCommands implements SlashCommand {
    private static final Logger log = LoggerFactory.getLogger(ForceCommands.class);
    private final ScheduledAnnouncements scheduledAnnouncements;

    public ForceCommands(ScheduledAnnouncements scheduledAnnouncements) {
        this.scheduledAnnouncements = scheduledAnnouncements;
    }

    @Override
    public Mono<Void> handle(ChatInputInteractionEvent event) {
        String sub = event.getOptions().getFirst().getName();
        InteractionApplicationCommandCallbackReplyMono replyMono = event.reply().withContent("ok").withEphemeral(true);
        if (sub.equals("daily_planning")) {
            return scheduledAnnouncements.sendDailyPlanning().then(replyMono);
        } else {
            return Mono.empty();
        }
    }

    @Override
    public ApplicationCommandRequest getRequest() {
        return ApplicationCommandRequest.builder()
                .name("force")
                .description("force commands")
                .addOption(ApplicationCommandOptionData.builder()
                        .type(ApplicationCommandOption.Type.SUB_COMMAND.getValue())
                        .name("daily_planning")
                        .description("Send the daily planning")
                        .build())
                .build();
    }
}
