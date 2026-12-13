package com.medcare.doctor_platform.service;

public interface VerificationMailService {

    void sendVerificationCode(String email, String code);

    void sendPasswordResetLink(String email, String token);
}
