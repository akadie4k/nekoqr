package com.example.nekoqr.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Accessors(chain = true)
@Data
public class AuthControllerDto {

    @Data
    @Accessors(chain = true)
    public static class RegisterRequest {

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_.-]{3,50}$",
                message = "Username must be 3-50 characters of A-Z a-z 0-9 _ . -")
        private String username;

        // BCrypt only uses the first 72 bytes, so longer passwords are rejected
        @NotBlank
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters")
        private String password;
    }

    @Data
    @Accessors(chain = true)
    public static class UserResponse {
        private UUID id;
        private String username;
        private LocalDateTime createdAt;
    }

}
