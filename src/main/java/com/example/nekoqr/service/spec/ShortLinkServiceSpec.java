package com.example.nekoqr.service.spec;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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

}
