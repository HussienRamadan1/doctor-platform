package com.medcare.doctor_platform.service;

public record PasswordResetRequestedEvent(String email, String token) {
}
