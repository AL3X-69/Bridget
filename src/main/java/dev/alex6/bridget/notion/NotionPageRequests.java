package dev.alex6.bridget.notion;

import dev.alex6.bridget.notion.entities.Page;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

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
}
