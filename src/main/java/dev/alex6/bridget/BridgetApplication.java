package dev.alex6.bridget;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.alex6.bridget.configuration.BridgetConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableScheduling
public class BridgetApplication {
    private final BridgetConfiguration configuration;
    private final ObjectMapper jacksonObjectMapper;


    public BridgetApplication(BridgetConfiguration configuration, ObjectMapper jacksonObjectMapper) {
        this.configuration = configuration;
        this.jacksonObjectMapper = jacksonObjectMapper;
    }

    public static void main(String[] args) {
        SpringApplication.run(BridgetApplication.class, args);
    }

    @Bean
    public WebClient notionWebClient() {
        return WebClient.builder()
                .baseUrl("https://api.notion.com/v1")
                .codecs(codecs -> {
                    codecs.defaultCodecs().jackson2JsonEncoder(
                            new Jackson2JsonEncoder(jacksonObjectMapper, MediaType.APPLICATION_JSON));
                    codecs.defaultCodecs().jackson2JsonDecoder(
                            new Jackson2JsonDecoder(jacksonObjectMapper, MediaType.APPLICATION_JSON));
                }).defaultHeaders(entries -> {
                    entries.add("Notion-Version", "2022-06-28");
                    entries.add("Content-Type", "application/json");
                    entries.add("Authorization", "Bearer " + configuration.getNotion().getApiKey());
                }).build();
    }
}
