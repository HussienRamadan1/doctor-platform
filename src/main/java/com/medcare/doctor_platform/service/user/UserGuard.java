package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Loads the acting user and checks the role of role-specific endpoints.
 */
@Component
@RequiredArgsConstructor
public class UserGuard {

    private final UserRepository userRepository;

    public User require(Long userId, UserRole role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                        "Authentication is required."));
        if (user.getRole() != role) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "This account does not have the required role.");
        }
        return user;
    }
}
