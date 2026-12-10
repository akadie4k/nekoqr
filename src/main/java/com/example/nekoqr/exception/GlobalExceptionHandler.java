package com.example.nekoqr.exception;


import com.example.nekoqr.controller.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Every random code collided with an existing one, even after maxAttempts retries.
    @ExceptionHandler(ShortCodeGenerationException.class)
    public ResponseEntity<ErrorResponse> handlerShortCodeGeneration(ShortCodeGenerationException ex) {
        log.error("Short code generation failed", ex);
        return build(HttpStatus.SERVICE_UNAVAILABLE, // 503 Server error response
                ex.getMessage());
    }

    // Alias the user asked for is already used by another link.
    @ExceptionHandler(AliasAlreadyTakenException.class)
    public ResponseEntity<ErrorResponse> handlerAliasTaken(AliasAlreadyTakenException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage()); // 409 Concurrent
    }

    // The request body failed @Valid checks bad URL or alias format
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerValidation(MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Invalid request");
        return build(HttpStatus.BAD_REQUEST, message); // 400
    }

    // Database constraint errors (unique key, NOT NULL, foreign key).
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Request conflicts with existing data"); // 409
    }

    // Short Link Not Found
    @ExceptionHandler(LinkNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerLinkNotFound(LinkNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage()); // 404
    }


    // Link Expired
    @ExceptionHandler(LinkExpiredException.class)
    public ResponseEntity<ErrorResponse> handlerLinkExpired(LinkExpiredException ex) {
        return build(HttpStatus.GONE, ex.getMessage()); // 410
    }

    // Username already use
    @ExceptionHandler(UsernameAlreadyTakenException.class)
    public ResponseEntity<ErrorResponse> handlerUsernameTaken(UsernameAlreadyTakenException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage()); // 409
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
