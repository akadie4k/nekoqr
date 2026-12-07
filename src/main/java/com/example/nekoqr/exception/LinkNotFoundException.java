package com.example.nekoqr.exception;


public class LinkNotFoundException extends RuntimeException{

    public LinkNotFoundException(String message) {
        super("Short Link not found : "  + message);
    }
}
