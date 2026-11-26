package dev.alex6.bridget.discord;

import dev.alex6.bridget.discord.commands.SlashCommand;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.rest.RestClient;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Profile("!no-discord")
@Component
public class DiscordEventListener implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(DiscordEventListener.class);

    private final GatewayDiscordClient gateway;
    private final RestClient client;
    private final List<SlashCommand> slashCommands;

    public DiscordEventListener(GatewayDiscordClient gateway, RestClient client, List<SlashCommand> slashCommands) {
        this.gateway = gateway;
        this.client = client;
        this.slashCommands = slashCommands;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        gateway.on(ChatInputInteractionEvent.class, e -> {
            for (SlashCommand slashCommand : slashCommands) {
                if (slashCommand.getRequest().name().equals(e.getCommandName())) return slashCommand.handle(e);
            }
            return Mono.error(new IllegalArgumentException("Unknown command: " + e.getCommandName()));
        }).subscribe();

        client.getApplicationService()
                .bulkOverwriteGlobalApplicationCommand(gateway.getSelfId().asLong(),
                        slashCommands.stream().map(SlashCommand::getRequest).toList())
                .doOnNext(unused -> logger.debug("Successfully registered Global Commands"))
                .doOnError(e -> logger.error("Failed to register global commands", e))
                .subscribe();
    }
}
