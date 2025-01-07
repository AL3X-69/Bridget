package dev.alex6.bridget.discord;

import discord4j.core.event.domain.interaction.ChatInputAutoCompleteEvent;
import reactor.core.publisher.Mono;

public interface AutocompleteListener {
    boolean optionMatches(String id);
    Mono<Void> handle(ChatInputAutoCompleteEvent event);
}
