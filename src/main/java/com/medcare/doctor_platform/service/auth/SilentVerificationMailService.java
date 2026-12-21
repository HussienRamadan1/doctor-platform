package com.medcare.doctor_platform.service.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

// Test-only provider: it keeps the build from sending real email. Gmail is the default everywhere else.
@Slf4j
@Service
@Profile("test")
public class SilentVerificationMailService implements VerificationMailService {

    @Override
    public void sendVerificationCode(String email, String code) {
        log.warn("No mail provider is configured. The verification code for {} was not sent.", email);
    }

    @Override
    public void sendPasswordResetLink(String email, String token) {
        log.warn("No mail provider is configured. The reset link for {} was not sent.", email);
    }
}
