package dev.alex6.bridget.web.errors;

import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import reactor.core.publisher.Mono;

import java.time.format.DateTimeParseException;

@ControllerAdvice
public class ErrorHandling {
    @ExceptionHandler(BadRequestException.class)
    public Mono<ResponseEntity<BadRequestException.BadRequestResponse>> badRequest(@NonNull BadRequestException e) {
        return Mono.just(ResponseEntity.badRequest().body(new BadRequestException.BadRequestResponse(e.getMessage())));
    }

    @ExceptionHandler(DateTimeParseException.class)
    public Mono<ResponseEntity<BadRequestException.BadRequestResponse>> invalidDate(@NonNull DateTimeParseException e) {
        return badRequest(new BadRequestException(e.getMessage()));
    }
}
