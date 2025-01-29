package dev.alex6.bridget.discord.listeners;

import discord4j.core.event.domain.interaction.ModalSubmitInteractionEvent;
import reactor.core.publisher.Mono;

public interface ModalListener {
    boolean modalMatches(String id);
    Mono<Void> handle(ModalSubmitInteractionEvent event);
}
