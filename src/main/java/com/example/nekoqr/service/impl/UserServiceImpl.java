package com.example.nekoqr.service.impl;

import com.example.nekoqr.entity.User;
import com.example.nekoqr.exception.UsernameAlreadyTakenException;
import com.example.nekoqr.mapper.UserMapper;
import com.example.nekoqr.repository.UserRepository;
import com.example.nekoqr.service.UserService;
import com.example.nekoqr.service.spec.UserServiceSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    // Create account
    @Override
    @Transactional
    public UserServiceSpec.UserResponse register(UserServiceSpec.Register register) {

        String username = register.getUsername().trim();

        // Check User Already exist
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyTakenException(username);
        }


        User user = new User();
        user.setUsername(username);

        // Bcrypt store password hash
        user.setPasswordHash(passwordEncoder.encode(register.getPassword()));

        // Save and flush
        user = userRepository.saveAndFlush(user);

        return mapper.toServiceResponse(user);

    }

}
