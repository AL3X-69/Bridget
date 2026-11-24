package dev.alex6.bridget.discord;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import discord4j.core.DiscordClient;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.ClientPresence;
import discord4j.discordjson.json.ApplicationCommandRequest;
import discord4j.rest.RestClient;
import jakarta.annotation.PreDestroy;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
public class DiscordService {
    private final GatewayDiscordClient gatewayDiscordClient;

    public DiscordService(BridgetConfiguration configuration) {
        this.gatewayDiscordClient = DiscordClient.create(configuration.getDiscord().getToken())
                .gateway()
                .setInitialPresence(shardInfo -> ClientPresence.online(ClientActivity.watching("the town inside me")))
                .login()
                .block();
    }

    @Bean
    public GatewayDiscordClient gatewayDiscordClient(BridgetConfiguration configuration) {
        return gatewayDiscordClient;
    }

    @Contract(" -> new")
    private @NonNull @Unmodifiable List<ApplicationCommandRequest> getCommands() {
        return List.of(
            ApplicationCommandRequest.builder()
                    .name("today")
                    .description("Get today schedule")
                    .build()
        );
    }

    @Bean
    public RestClient discordRestClient() {
        return gatewayDiscordClient.getRestClient();
    }

    @PreDestroy
    public void shutdown() {
        gatewayDiscordClient.logout().block(Duration.ofSeconds(5));
    }
}
