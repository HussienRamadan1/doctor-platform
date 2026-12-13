package com.medcare.doctor_platform.dto.response;

import com.medcare.doctor_platform.entity.UserRole;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        Instant expiresAt,
        Long userId,
        String fullName,
        String email,
        UserRole role,
        boolean emailVerified,
        Long profileId) {
}
