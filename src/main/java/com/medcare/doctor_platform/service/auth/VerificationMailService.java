package com.medcare.doctor_platform.service.auth;

public interface VerificationMailService {

    void sendVerificationCode(String email, String code);

    void sendPasswordResetLink(String email, String token);
}
