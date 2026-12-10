package com.example.nekoqr.service.spec;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Accessors(chain = true)
@Data
public class UserServiceSpec {

    @Accessors(chain = true)
    @Data
    public static class UserResponse {
        private UUID id;
        private String username;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Accessors(chain = true)
    public static class Register {
        private String username;
        private String password;
    }

    @Accessors(chain = true)
    @Data
    public static class Login {
        private String username;
        private String password;
    }

    @Accessors(chain = true)
    @Data
    public static class TokenResponse {
        private String accessToken;
        private String tokenType = "Bearer";
        private Instant expiresAt;
    }

}
