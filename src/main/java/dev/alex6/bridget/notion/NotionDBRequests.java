package dev.alex6.bridget.notion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.alex6.bridget.notion.entities.Database;
import dev.alex6.bridget.notion.entities.Page;
import dev.alex6.bridget.notion.entities.PaginatedResponse;
import dev.alex6.bridget.util.JacksonUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

public class NotionDBRequests {
    private final ObjectMapper mapper = JacksonUtils.createMapper();
    private final HttpClient client;
    private final String id;

    public NotionDBRequests(HttpClient client, String id) {
        this.client = client;
        this.id = id;
    }

    public Mono<Database> getDB() {
        return client.get()
                .uri("/databases/" + id)
                .responseContent()
                .aggregate()
                .asString()
                .flatMap(s -> {
                    try {
                        return Mono.just(mapper.readValue(s, Database.class));
                    } catch (JsonProcessingException e) {
                        return Mono.error(e);
                    }
                });
    }

    public Flux<Page> getDBPages() {
        String uri = "/databases/" + id + "query";
        return client.post()
                .uri(uri)
                .responseContent()
                .aggregate()
                .asString()
                .flatMapMany(s -> {
                    try {
                        TypeReference<PaginatedResponse<Page>> typeRef = new TypeReference<>() {};
                        return mapper.readValue(s, typeRef).aggregateAll(client, uri);
                    } catch (JsonProcessingException e) {
                        return Flux.error(e);
                    }
                });
    }
}
