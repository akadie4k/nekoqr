package com.example.nekoqr.service.spec;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Accessors(chain = true)
@Data
public class ShortLinkServiceSpec {

    @Accessors(chain = true)
    @Data
    public static class CreateLinkRequest {
        private String originalUrl;
        private String customAlias;
        private LocalDateTime expiresAt;
    }

    @Accessors(chain = true)
    @Data
    public static class ShortLinkResponse {
        private String shortCode;
        private String originalUrl;
        private String shortUrl;
        private Long clickCount;
        private boolean isActive;
        private LocalDateTime expiresAt;
        private LocalDateTime createdAt;
    }

}
