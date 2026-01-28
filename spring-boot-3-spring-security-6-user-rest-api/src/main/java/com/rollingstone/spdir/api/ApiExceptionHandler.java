package com.rollingstone.spdir.api;


import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, Object> denied(AccessDeniedException ex) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "error", "access_denied",
                "message", ex.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> generic(Exception ex) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "error", "server_error",
                "message", ex.getMessage()
        );
    }
}

