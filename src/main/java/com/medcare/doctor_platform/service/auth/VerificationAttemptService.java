package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.config.AuthProperties;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VerificationAttemptService {

    private final UserRepository userRepository;
    private final AuthProperties authProperties;

    // Runs in its own transaction so the counter is saved even when the caller rolls back.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailedAttempt(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            int attempts = user.getVerificationAttempts() + 1;
            user.setVerificationAttempts(attempts);
            if (attempts >= authProperties.getMaxVerificationAttempts()) {
                user.setVerificationCodeHash(null);
                user.setVerificationCodeExpiresAt(null);
            }
            userRepository.save(user);
        });
    }
}
