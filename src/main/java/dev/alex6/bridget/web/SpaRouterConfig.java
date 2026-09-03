package dev.alex6.bridget.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class SpaRouterConfig {
    @Bean
    public RouterFunction<ServerResponse> spaRouter(@Value("classpath:/static/index.html") Resource indexHtml) {
        RequestPredicate notApi = request -> !request.path().startsWith("/api/");

        return RouterFunctions.route()
                .nest(notApi, builder -> builder
                        .resources("/**", new ClassPathResource("static/"))
                        .GET("/**", request -> ServerResponse.ok()
                                .contentType(MediaType.TEXT_HTML)
                                .bodyValue(indexHtml))
                )
                .build();
    }
}
