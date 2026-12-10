package com.example.nekoqr.service;

import com.example.nekoqr.service.spec.UserServiceSpec;

public interface UserService {

    // Create
    UserServiceSpec.UserResponse register(UserServiceSpec.Register register);

}
