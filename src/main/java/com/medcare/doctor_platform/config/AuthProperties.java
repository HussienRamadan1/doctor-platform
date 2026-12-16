package com.medcare.doctor_platform.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    private String termsVersion = "1.0";
    private long verificationCodeTtlMinutes = 10;
    private long verificationResendCooldownSeconds = 60;
    private int maxVerificationAttempts = 5;
    private long resetTokenTtlMinutes = 30;
    private int minPasswordLength = 8;
}
