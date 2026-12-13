package com.medcare.doctor_platform.config;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.entity.UserStatus;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Creates the first admin account from the environment when the email is not registered yet.
 * The seed is idempotent and never updates an existing password.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {

    private static final String ADMIN_FULL_NAME = "System Admin";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties authProperties;
    private final AdminSeedProperties seedProperties;

    @Override
    public void run(ApplicationArguments args) {
        String email = emailOrNull(seedProperties.getEmail());
        String phone = textOrNull(seedProperties.getPhone());
        String password = textOrNull(seedProperties.getPassword());

        if (email == null && phone == null && password == null) {
            return;
        }
        if (email == null || phone == null || password == null) {
            throw new IllegalStateException(
                    "Admin seed is incomplete. Set ADMIN_EMAIL, ADMIN_PASSWORD and ADMIN_PHONE, or set none of them.");
        }
        if (password.length() < authProperties.getMinPasswordLength()) {
            throw new IllegalStateException("Admin seed password is too short. Use at least "
                    + authProperties.getMinPasswordLength() + " characters.");
        }
        if (userRepository.existsByEmail(email)) {
            return;
        }

        userRepository.save(User.builder()
                .fullName(ADMIN_FULL_NAME)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .phone(phone)
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build());

        log.info("Admin seed created the account {}.", email);
    }

    private static String emailOrNull(String value) {
        return StringUtils.hasText(value) ? value.trim().toLowerCase(Locale.ROOT) : null;
    }

    private static String textOrNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
