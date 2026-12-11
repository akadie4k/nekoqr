package com.example.nekoqr.controller;

import com.example.nekoqr.controller.dto.AuthControllerDto;
import com.example.nekoqr.mapper.UserMapper;
import com.example.nekoqr.service.UserService;
import com.example.nekoqr.service.spec.UserServiceSpec;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final UserMapper mapper;

    // Create an account. Returns 201 with the public account info.
    @PostMapping("/register")
    public ResponseEntity<AuthControllerDto.UserResponse> register(
            @Valid @RequestBody AuthControllerDto.RegisterRequest request) {

        UserServiceSpec.UserResponse created = userService.register(mapper.toServiceRequest(request));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toControllerResponse(created));

    }

}
