package com.medcare.doctor_platform.security;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.enums.UserStatus;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-for-the-doctor-platform-tests-0123456789";

    @Test
    void aTokenFromAnotherIssuerIsRejected() {
        JwtService issuer = serviceWithIssuer("enaya");
        JwtService otherIssuer = serviceWithIssuer("another-issuer");

        String token = issuer.issue(user(), false).token();

        assertThrows(JwtException.class, () -> otherIssuer.parse(token));
    }

    @Test
    void aValidTokenIsParsedWithTheUserIdAndTokenVersion() {
        JwtService service = serviceWithIssuer("enaya");
        JwtService.IssuedToken issued = service.issue(user(), false);

        JwtService.ParsedToken parsed = service.parse(issued.token());

        assertEquals(7L, parsed.userId());
        assertEquals(2, parsed.tokenVersion());
    }

    private JwtService serviceWithIssuer(String issuer) {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        properties.setIssuer(issuer);
        return new JwtService(properties);
    }

    private User user() {
        return User.builder()
                .id(7L)
                .fullName("Test User")
                .email("jwt@example.com")
                .passwordHash("hash")
                .phone("+966500000999")
                .role(UserRole.PATIENT)
                .status(UserStatus.ACTIVE)
                .tokenVersion(2)
                .build();
    }
}
