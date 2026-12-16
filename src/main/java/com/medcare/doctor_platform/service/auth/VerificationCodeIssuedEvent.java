package com.medcare.doctor_platform.service.auth;

public record VerificationCodeIssuedEvent(String email, String code) {
}
