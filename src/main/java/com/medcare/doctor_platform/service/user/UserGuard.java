package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Checks the role of role-specific endpoints against the acting principal.
 */
@Component
public class UserGuard {

    public User require(User actor, UserRole role) {
        if (actor == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                    "Authentication is required.");
        }
        if (actor.getRole() != role) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "This account does not have the required role.");
        }
        return actor;
    }
}
