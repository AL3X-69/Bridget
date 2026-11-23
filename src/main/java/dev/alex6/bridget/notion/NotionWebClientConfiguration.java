package dev.alex6.bridget.notion;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.JacksonJsonDecoder;
import org.springframework.http.codec.json.JacksonJsonEncoder;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class NotionWebClientConfiguration {
    private final JsonMapper jacksonObjectMapper;
    private final BridgetConfiguration configuration;

    public NotionWebClientConfiguration(JsonMapper jacksonObjectMapper, BridgetConfiguration configuration) {
        this.jacksonObjectMapper = jacksonObjectMapper;
        this.configuration = configuration;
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
