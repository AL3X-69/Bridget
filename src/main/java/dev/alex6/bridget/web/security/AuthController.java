package dev.alex6.bridget.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping(value = "/login")
    public Mono<ResponseEntity<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.username, loginRequest.password)
            );
            String token = jwtService.generateToken(loginRequest.username);
            return Mono.just(ResponseEntity.ok(new LoginResponse(loginRequest.username, token))
            );
        } catch (Exception e) {
            log.debug("Failed login for user {}", loginRequest.username, e);
            return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        }
    }

    @GetMapping("/me")
    public Mono<ResponseEntity<MeResponse>> me(@AuthenticationPrincipal User user) {
        return Mono.just(user == null
                ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
                : ResponseEntity.ok(new MeResponse(user.getUsername()))
        );
    }

    public record LoginRequest(String username, String password) {}
    public record LoginResponse(String username, String token) {}
    public record MeResponse(String username) {}
}
