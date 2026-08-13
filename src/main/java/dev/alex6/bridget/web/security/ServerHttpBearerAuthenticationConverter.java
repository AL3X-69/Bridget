package dev.alex6.bridget.web.security;

import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ServerHttpBearerAuthenticationConverter implements ServerAuthenticationConverter {
    private final JwtService jwtService;
    private final UserDetails userDetails;

    public ServerHttpBearerAuthenticationConverter(JwtService jwtService, UserDetails userDetails) {
        this.jwtService = jwtService;
        this.userDetails = userDetails;
    }

    @Override
    public @NonNull Mono<Authentication> convert(@NonNull ServerWebExchange exchange) {
        return Mono.justOrEmpty(exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION))
                .log()
                .flatMapMany(Flux::fromIterable)
                .map(s -> s.substring(7))
                .next()
                .flatMap(jwtService::validateToken)
                .map(jws -> new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                ));
    }
}
