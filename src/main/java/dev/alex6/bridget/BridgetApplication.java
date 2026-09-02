package dev.alex6.bridget;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.JacksonJsonDecoder;
import org.springframework.http.codec.json.JacksonJsonEncoder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication
@EnableScheduling
public class BridgetApplication {
    private final BridgetConfiguration configuration;
    private final JsonMapper jacksonObjectMapper;


    public BridgetApplication(BridgetConfiguration configuration, JsonMapper jacksonObjectMapper) {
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
                    codecs.defaultCodecs().jacksonJsonEncoder(
                            new JacksonJsonEncoder(jacksonObjectMapper, MediaType.APPLICATION_JSON));
                    codecs.defaultCodecs().jacksonJsonDecoder(
                            new JacksonJsonDecoder(jacksonObjectMapper, MediaType.APPLICATION_JSON));
                }).defaultHeaders(entries -> {
                    entries.add("Notion-Version", "2022-06-28");
                    entries.add("Content-Type", "application/json");
                    entries.add("Authorization", "Bearer " + configuration.getNotion().getApiKey());
                }).build();
    }
}
