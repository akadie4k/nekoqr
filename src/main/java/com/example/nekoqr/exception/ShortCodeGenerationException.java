package com.example.nekoqr.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;


public class ShortCodeGenerationException extends RuntimeException{
    public ShortCodeGenerationException(String message) {
        super(message);
    }
}
