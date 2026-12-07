package com.example.nekoqr.exception;


public class LinkNotFoundException extends RuntimeException{

    public LinkNotFoundException(String code) {
        super("Short Link not found : "  + code);
    }
}
