package com.example.nekoqr.service;

import com.example.nekoqr.config.ShortCodeProperties;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class ShortCodeGenerator {

    private static final String BASE62 =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final SecureRandom secureRandom = new SecureRandom();

    private final ShortCodeProperties shortCodeProperties;

    public ShortCodeGenerator(ShortCodeProperties shortCodeProperties) {
        this.shortCodeProperties = shortCodeProperties;
    }

    public String getBase62() {

        int length = shortCodeProperties.getLength();

        if (length <= 0) {
            throw new IllegalArgumentException("Short code length must be greater than 0");
        }

        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(BASE62.length()); // 0-61
            code.append(BASE62.charAt(index)); // Get the character at this position;
        }

        return code.toString();

    }

}
