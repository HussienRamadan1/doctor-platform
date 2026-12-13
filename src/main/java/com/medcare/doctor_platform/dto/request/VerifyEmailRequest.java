package com.medcare.doctor_platform.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyEmailRequest(
        @NotBlank(message = "Email is required.")
        @Email(message = "Email format is not valid.")
        String email,

        @NotBlank(message = "Code is required.")
        @Pattern(regexp = "^[0-9]{6}$", message = "Code must have 6 digits.")
        String code) {
}
