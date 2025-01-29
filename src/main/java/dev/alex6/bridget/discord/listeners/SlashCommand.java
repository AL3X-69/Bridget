package dev.alex6.bridget.discord.listeners;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public interface SlashCommand {
    Mono<Void> handle(ChatInputInteractionEvent event);
    ApplicationCommandRequest getRequest();
}
