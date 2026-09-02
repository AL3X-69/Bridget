package dev.alex6.bridget.notion;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.alex6.bridget.notion.entities.Page;
import dev.alex6.bridget.notion.entities.PageProperty;
import dev.alex6.bridget.util.JacksonUtils;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

public class NotionPageRequests {
    private final WebClient client;

    public NotionPageRequests(WebClient client) {
        this.client = client;
    }

    public Mono<Page> getPage(String pageId) {
        return client.get()
                .uri("/pages/{pageId}", pageId)
                .retrieve()
                .bodyToMono(Page.class);
    }

    public Mono<Page> createPage(Page page) {
        return client.post()
                .uri("/pages")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(page)
                .retrieve()
                .bodyToMono(Page.class);
    }

    public Mono<Page> updatePageProperties(String id, Map<String, PageProperty> properties) {
        ObjectMapper mapper = JacksonUtils.createMapper();
        return client.patch()
                .uri("/pages/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapper.createObjectNode().set("properties", mapper.valueToTree(properties)))
                .retrieve()
                .bodyToMono(Page.class);
    }
}
