package com.medcare.doctor_platform.dto.request;

public record UpdateMeRequest(
        Boolean visitNotifications,
        Boolean marketingNotifications,
        Boolean locationSharingAllowed) {
}
