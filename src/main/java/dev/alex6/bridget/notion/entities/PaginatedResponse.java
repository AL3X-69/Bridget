package dev.alex6.bridget.notion.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.alex6.bridget.util.JacksonUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.ByteBufMono;
import reactor.netty.http.client.HttpClient;

import java.util.LinkedList;
import java.util.List;

public class PaginatedResponse<T> extends NotionEntity {
    private Boolean hasMore;
    private String nextCursor;
    private List<T> results;
    private String type;

    public Boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(Boolean hasMore) {
        this.hasMore = hasMore;
    }

    public String getNextCursor() {
        return nextCursor;
    }

    public void setNextCursor(String nextCursor) {
        this.nextCursor = nextCursor;
    }

    public List<T> getResults() {
        return results;
    }

    public void setResults(List<T> results) {
        this.results = results;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @JsonIgnore
    public Flux<T> aggregateAll(HttpClient client, String url, ObjectNode body) {
        if (!hasMore) return Flux.fromIterable(results);
        ObjectMapper mapper = JacksonUtils.createMapper();
        String cursor = nextCursor;
        try {
            return client
                    .headers(headers -> headers.add("Content-Type", "application/json"))
                    .post()
                    .uri(url)
                    .send(ByteBufMono.fromString(Mono.just(
                            mapper.writeValueAsString(body.put("start_cursor", cursor)))))
                    .responseContent()
                    .aggregate()
                    .asString()
                    .flatMapMany(s -> {
                        try {
                            TypeReference<PaginatedResponse<T>> typeRef = new TypeReference<>() {};
                            PaginatedResponse<T> next = mapper.readValue(s, typeRef);
                            return Flux.merge(Flux.fromIterable(results), next.aggregateAll(client, url, body));
                        } catch (JsonProcessingException e) {
                            return Flux.error(e);
                        }
                    });
        } catch (JsonProcessingException e) {
            return Flux.error(e);
        }
    }

    @JsonIgnore
    public Flux<T> aggregateAll(HttpClient client, String url) {
        return aggregateAll(client, url, JacksonUtils.createMapper().createObjectNode());
    }
}
