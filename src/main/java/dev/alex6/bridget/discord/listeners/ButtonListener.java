package dev.alex6.bridget.discord.listeners;

import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import reactor.core.publisher.Mono;

public interface ButtonListener {
    boolean buttonMatches(String id);
    Mono<Void> handle(ButtonInteractionEvent event);
}
