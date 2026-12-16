package com.medcare.doctor_platform.security;

import com.medcare.doctor_platform.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final String CLAIM_TOKEN_VERSION = "tokenVersion";

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        String secret = properties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.security.jwt.secret (JWT_SECRET) must have at least 32 bytes.");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public IssuedToken issue(User user, boolean rememberMe) {
        Instant now = Instant.now();
        long lifetime = rememberMe ? properties.getRememberMeExpirationMs() : properties.getExpirationMs();
        Instant expiresAt = now.plusMillis(lifetime);
        String token = Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(String.valueOf(user.getId()))
                .claim(CLAIM_TOKEN_VERSION, user.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
        return new IssuedToken(token, expiresAt);
    }

    public ParsedToken parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Integer tokenVersion = claims.get(CLAIM_TOKEN_VERSION, Integer.class);
        return new ParsedToken(Long.valueOf(claims.getSubject()), tokenVersion == null ? 0 : tokenVersion);
    }

    public record IssuedToken(String token, Instant expiresAt) {
    }

    public record ParsedToken(Long userId, int tokenVersion) {
    }
}
