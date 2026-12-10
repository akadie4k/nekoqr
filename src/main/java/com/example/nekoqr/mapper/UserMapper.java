package com.example.nekoqr.mapper;

import com.example.nekoqr.entity.User;
import com.example.nekoqr.service.spec.UserServiceSpec;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    // Entity -> Service
    UserServiceSpec.UserResponse toServiceResponse(User user);

}
