package dev.academy.service;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public class DomainException extends RuntimeException {
    private final HttpStatus status;

    private DomainException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static DomainException missing(String resource) {
        return new DomainException(HttpStatus.NOT_FOUND, "Объект не найден (" + resource + ")");
    }

    public static DomainException invalid(String message) {
        return new DomainException(HttpStatus.BAD_REQUEST, message);
    }

    public static DomainException forbidden(String message) {
        return new DomainException(HttpStatus.FORBIDDEN, message);
    }

    public static DomainException conflict(String message) {
        return new DomainException(HttpStatus.CONFLICT, message);
    }
}
