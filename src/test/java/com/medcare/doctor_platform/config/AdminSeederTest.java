package com.medcare.doctor_platform.config;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.entity.UserStatus;
import com.medcare.doctor_platform.repository.UserRepository;
import com.medcare.doctor_platform.service.user.ProfileIdResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AdminSeederTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthProperties authProperties;

    @Autowired
    private ProfileIdResolver profileIdResolver;

    private String runId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private AdminSeeder seeder(String email, String password, String phone) {
        AdminSeedProperties props = new AdminSeedProperties();
        props.setEmail(email);
        props.setPassword(password);
        props.setPhone(phone);
        return new AdminSeeder(userRepository, passwordEncoder, authProperties, props);
    }

    @Test
    void createsOneAdminWithoutARoleProfile() {
        String runId = runId();
        String email = "Admin-" + runId + "@Example.com";
        seeder("  " + email + "  ", "Password123", "+96650000" + runId).run(null);

        User admin = userRepository.findByEmail(email.toLowerCase()).orElseThrow();
        assertEquals(UserRole.ADMIN, admin.getRole());
        assertEquals(UserStatus.ACTIVE, admin.getStatus());
        assertTrue(admin.isEmailVerified());
        assertTrue(passwordEncoder.matches("Password123", admin.getPasswordHash()));
        assertNull(profileIdResolver.resolve(admin), "an admin has no role profile");
    }

    @Test
    void aSecondRunDoesNotCreateAnotherAccount() {
        String runId = runId();
        String email = "repeat-" + runId + "@example.com";
        String phone = "+96650100" + runId;

        seeder(email, "Password123", phone).run(null);
        seeder(email, "Password123", phone).run(null);

        long matches = userRepository.findAll().stream()
                .filter(user -> email.equals(user.getEmail()))
                .count();
        assertEquals(1L, matches);
    }

    @Test
    void createsNothingWhenAllValuesAreMissing() {
        long usersBefore = userRepository.count();
        long adminsBefore = userRepository.countByRole(UserRole.ADMIN);

        seeder(null, null, null).run(null);
        seeder("  ", " ", "").run(null);

        assertEquals(usersBefore, userRepository.count());
        assertEquals(adminsBefore, userRepository.countByRole(UserRole.ADMIN));
    }

    @Test
    void failsWhenThePasswordIsMissing() {
        String runId = runId();
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> seeder("admin-" + runId + "@example.com", "  ", "+96650200" + runId).run(null));
        assertTrue(error.getMessage().contains("incomplete"));
    }

    @Test
    void failsWhenThePasswordIsShort() {
        String runId = runId();
        assertThrows(IllegalStateException.class,
                () -> seeder("admin-" + runId + "@example.com", "short", "+96650300" + runId).run(null));
    }
}
