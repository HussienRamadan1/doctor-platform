package com.medcare.doctor_platform.dto.response;

import com.medcare.doctor_platform.entity.UserRole;

public record RegisterResponse(
        String message,
        Long userId,
        String fullName,
        String email,
        UserRole role,
        boolean emailVerified,
        Long profileId) {
}
