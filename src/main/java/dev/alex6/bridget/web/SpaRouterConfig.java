package dev.alex6.bridget.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.io.IOException;
import java.nio.charset.Charset;

@Configuration
public class SpaRouterConfig {
    @Value("${spring.profiles.active}")
    private String profile;

    @Bean
    public RouterFunction<ServerResponse> spaRouter() throws IOException {
        if (!profile.equals("release")) return null;
        RequestPredicate notApi = request -> !request.path().startsWith("/api/")
                && !request.path().startsWith("/auth/");

        String body = StreamUtils.copyToString(new ClassPathResource("static/index.html").getInputStream(), Charset.defaultCharset());

        return RouterFunctions.route()
                .nest(notApi, builder -> builder
                        .resources("/**", new ClassPathResource("static/"))
                        .GET("/**", request -> ServerResponse.ok()
                                .contentType(MediaType.TEXT_HTML)
                                .bodyValue(body))
                )
                .build();
    }
}
