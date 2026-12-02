package com.example.nekoqr.controller.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@Accessors(chain = true)
public class ShortLinkControllerDto {


    @Accessors(chain = true)
    @Data
    public static class CreateLinkRequest {

        @NotBlank
        @Size(max = 2048)
        @Pattern(regexp = "^https://.+", message = "URL must start with http:// or https://")
        private String originalUrl;

        @Pattern(regexp = "^[A-za-z0-9_-]{3,16}$",
        message = "Custom alias must be 3-16 characters of A-Z a-z 0-9 _ -")
        private String customAlias;

        @Future(message = "Expiration date must be in the future")
        private LocalDateTime expiresAt;
    }

    @Accessors(chain = true)
    @Data
    public static class ShortLinkResponse {
        private String shortCode;
        private String originalUrl;
        private String shortUrl;
        private Long clickCount;
        private Boolean isActive;
        private LocalDateTime expiresAt;
        private LocalDateTime createdAt;
    }

}
