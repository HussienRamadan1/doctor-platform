package com.medcare.doctor_platform.dto.response;

import com.medcare.doctor_platform.entity.UserRole;

public record UserMeResponse(
        Long userId,
        String fullName,
        String email,
        String phone,
        UserRole role,
        boolean emailVerified,
        String avatarRef,
        Long profileId,
        boolean visitNotifications,
        boolean marketingNotifications,
        boolean locationSharingAllowed) {
}
