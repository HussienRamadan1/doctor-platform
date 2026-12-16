package com.medcare.doctor_platform.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "Email is required.")
        @Email(message = "Email format is not valid.")
        String email) {
}
