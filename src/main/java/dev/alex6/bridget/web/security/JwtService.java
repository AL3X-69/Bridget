package dev.alex6.bridget.web.security;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String ISSUER = "bridget.alex6.dev";
    private final BridgetConfiguration configuration;
    private final SecretKey secretKey;

    public JwtService(BridgetConfiguration configuration) {
        this.configuration = configuration;
        secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(configuration.getSecretKey()));
    }

    public String generateToken(String subject) {
        return Jwts.builder()
                .subject(subject)
                .issuedAt(new Date())
                .issuer(ISSUER)
                .expiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .signWith(secretKey)
                .compact();
    }

    public Mono<Jws<Claims>> validateToken(String token) {
        log.debug("Validating token {}", token);
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            if (jws.getPayload().getExpiration().after(new Date())
                    && jws.getPayload().getSubject().equals(configuration.getUsername())
                    && jws.getPayload().getIssuer().equals(ISSUER))
                return Mono.just(jws);
        } catch (JwtException e) {
            log.debug("Invalid token", e);
        }
        return Mono.empty();
    }
}
