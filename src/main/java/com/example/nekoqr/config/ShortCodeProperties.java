package com.example.nekoqr.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@ConfigurationProperties(prefix = "neko.shortcode")
@Validated
@Getter
@Setter
public class ShortCodeProperties {

    // Length of random generate short code
    @Min(4)
    @Max(16)
    private int length = 6;

    // How many times to regenerate when a code already exists in database.
    @Min(1)
    @Max(10)
    private int maxAttempts = 5;

}
