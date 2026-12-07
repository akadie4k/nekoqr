package com.example.nekoqr.exception;

// Throw when a link exists but is deactivated
public class LinkExpiredException extends RuntimeException {

    public LinkExpiredException(String message) {
        super("Short Link is no longer available : " + message);
    }
}
