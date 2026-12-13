package com.medcare.doctor_platform.dto.request;

import com.medcare.doctor_platform.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Full name is required.")
        @Size(max = 120, message = "Full name must have at most 120 characters.")
        String fullName,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email format is not valid.")
        @Size(max = 160, message = "Email must have at most 160 characters.")
        String email,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, max = 72, message = "Password must have between 8 and 72 characters.")
        String password,

        @NotBlank(message = "Phone is required.")
        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Phone must be a valid international number.")
        String phone,

        @NotNull(message = "Role is required.")
        UserRole role,

        Boolean acceptTerms) {
}
