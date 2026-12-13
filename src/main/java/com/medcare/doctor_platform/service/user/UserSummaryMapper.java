package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.dto.response.LoginResponse;
import com.medcare.doctor_platform.dto.response.RegisterResponse;
import com.medcare.doctor_platform.dto.response.UserMeResponse;
import com.medcare.doctor_platform.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface UserSummaryMapper {

    String REGISTER_MESSAGE = "Account created. Check your email for the verification code.";

    @Mapping(target = "message", constant = REGISTER_MESSAGE)
    @Mapping(target = "userId", source = "user.id")
    RegisterResponse toRegisterResponse(User user, Long profileId);

    @Mapping(target = "userId", source = "user.id")
    LoginResponse toLoginResponse(User user, Long profileId, String accessToken, Instant expiresAt);

    @Mapping(target = "userId", source = "user.id")
    UserMeResponse toMeResponse(User user, Long profileId);
}
