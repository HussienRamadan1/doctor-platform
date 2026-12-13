package com.medcare.doctor_platform.service.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("dev")
public class LoggingVerificationMailService implements VerificationMailService {

    @Override
    public void sendVerificationCode(String email, String code) {
        log.info("[DEV MAIL] verification code for {} is {}", email, code);
    }

    @Override
    public void sendPasswordResetLink(String email, String token) {
        log.info("[DEV MAIL] password reset token for {} is {}", email, token);
    }
}
