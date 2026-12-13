package com.medcare.doctor_platform.service;

import com.medcare.doctor_platform.dto.response.LoginResponse;
import com.medcare.doctor_platform.dto.response.RegisterResponse;
import com.medcare.doctor_platform.dto.response.UserMeResponse;
import com.medcare.doctor_platform.entity.User;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Plain response mapper. It never reads the database: the profile id comes from the caller.
 */
@Component
public class UserSummaryMapper {

    public RegisterResponse toRegisterResponse(User user, Long profileId) {
        return new RegisterResponse(
                "Account created. Check your email for the verification code.",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified(),
                profileId);
    }

    public LoginResponse toLoginResponse(User user, Long profileId, String accessToken, Instant expiresAt) {
        return new LoginResponse(
                accessToken,
                expiresAt,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified(),
                profileId);
    }

    public UserMeResponse toMeResponse(User user, Long profileId) {
        return new UserMeResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isEmailVerified(),
                user.getAvatarRef(),
                profileId,
                user.isVisitNotifications(),
                user.isMarketingNotifications(),
                user.isLocationSharingAllowed());
    }
}
