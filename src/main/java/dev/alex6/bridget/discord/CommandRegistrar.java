package dev.alex6.bridget.discord;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import dev.alex6.bridget.discord.listeners.AutocompleteListener;
import dev.alex6.bridget.discord.listeners.ButtonListener;
import dev.alex6.bridget.discord.listeners.ModalListener;
import dev.alex6.bridget.discord.listeners.SlashCommand;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.event.domain.interaction.ChatInputAutoCompleteEvent;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.event.domain.interaction.ModalSubmitInteractionEvent;
import discord4j.rest.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class CommandRegistrar implements ApplicationRunner {
    private final List<SlashCommand> slashCommands;
    private final List<ButtonListener> buttonListeners;
    private final List<ModalListener> modalListeners;
    private final List<AutocompleteListener> autocompleteListeners;
    private final RestClient client;
    private final GatewayDiscordClient gateway;
    private final BridgetConfiguration configuration;

    private static final Logger logger = LoggerFactory.getLogger(CommandRegistrar.class);

    public CommandRegistrar(List<SlashCommand> slashCommands, List<ButtonListener> buttonListeners, List<ModalListener> modalListeners, List<AutocompleteListener> autocompleteListeners, RestClient client,
                            GatewayDiscordClient gateway, BridgetConfiguration configuration) {
        this.slashCommands = slashCommands;
        this.buttonListeners = buttonListeners;
        this.modalListeners = modalListeners;
        this.autocompleteListeners = autocompleteListeners;
        this.client = client;
        this.gateway = gateway;
        this.configuration = configuration;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long id = client.getApplicationId().block();

        if (id == null) {
            logger.error("Cannot register commands: application id is null");
            return;
        }

        gateway.on(ChatInputInteractionEvent.class, e -> {
            for (SlashCommand slashCommand : slashCommands) {
                if (slashCommand.getRequest().name().equals(e.getCommandName())) return slashCommand.handle(e);
            }
            return Mono.error(new IllegalArgumentException("unknown command: " + e.getCommandName()));
        }).subscribe();

        gateway.on(ButtonInteractionEvent.class, e -> {
            for (ButtonListener listener : buttonListeners) {
                if (listener.buttonMatches(e.getCustomId())) return listener.handle(e);
            }
            return Mono.error(new IllegalArgumentException("no listener for button: " + e.getCustomId()));
        }).subscribe();

        gateway.on(ModalSubmitInteractionEvent.class, e -> {
            for (ModalListener listener : modalListeners) {
                if (listener.modalMatches(e.getCustomId())) return listener.handle(e);
            }
            return Mono.error(new IllegalArgumentException("no listener for modal: " + e.getCustomId()));
        }).subscribe();

        gateway.on(ChatInputAutoCompleteEvent.class, e -> {
            for (AutocompleteListener listener : autocompleteListeners) {
                if (listener.optionMatches(e.getFocusedOption().getName())) return listener.handle(e);
            }
            return Mono.error(new IllegalArgumentException("no listener for option: " + e.getFocusedOption().getName()));
        }).subscribe();

        client.getApplicationService().bulkOverwriteGuildApplicationCommand(id, configuration.getDiscord().getGuild(),
                slashCommands.stream().map(SlashCommand::getRequest).toList())
                .doOnNext(_ -> logger.debug("Successfully registered Global Commands"))
                .doOnError(e -> logger.error("Failed to register global commands", e))
                .subscribe();
    }
}
