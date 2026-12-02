package com.example.nekoqr.exception;


import com.example.nekoqr.controller.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ShortCodeGenerationException.class)
    public ResponseEntity<ErrorResponse> ShortCodeGeneration(ShortCodeGenerationException ex) {
        log.error("Short code generation failed", ex);
        return build(HttpStatus.SERVICE_UNAVAILABLE, // 503 Server error response
                ex.getMessage());
    }

    public ResponseEntity<ErrorResponse> AliasTaken(AliasAlreadyTakenException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage()); // 409 Concurrent
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                Instant.now()
        );

        return ResponseEntity.status(status).body(body);
    }

}
