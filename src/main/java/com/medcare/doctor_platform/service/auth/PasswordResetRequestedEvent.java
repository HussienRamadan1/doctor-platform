package com.medcare.doctor_platform.service.auth;

public record PasswordResetRequestedEvent(String email, String token) {
}
