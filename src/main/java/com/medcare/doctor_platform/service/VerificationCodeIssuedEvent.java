package com.medcare.doctor_platform.service;

public record VerificationCodeIssuedEvent(String email, String code) {
}
