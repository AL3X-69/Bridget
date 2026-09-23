package dev.alex6.bridget.web.errors;

public class BadRequestException extends Exception {
    public BadRequestException(String message) {
        super(message);
    }

    public record BadRequestResponse(String message) {}
}
