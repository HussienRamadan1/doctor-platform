package com.medcare.doctor_platform.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {

    private String secret;
    private String issuer = "enaya";
    private long expirationMs = 86_400_000L;
    private long rememberMeExpirationMs = 604_800_000L;
}
