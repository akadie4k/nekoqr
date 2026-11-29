package com.example.nekoqr.service.spec;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
        private String userName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

}
