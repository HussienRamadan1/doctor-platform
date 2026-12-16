package com.medcare.doctor_platform.dto.request;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdatePatientProfileRequest(
        @Past LocalDate dateOfBirth,
        @Size(max = 5) String bloodType,
        @Size(max = 2000) String chronicCondition,
        @Size(max = 2000) String drugAllergy,
        @Size(max = 120) String emergencyContactName,
        @Size(max = 20) @Pattern(regexp = "^$|^\\+?[0-9]{8,15}$") String emergencyContactPhone,
        @Size(max = 80) String city,
        @Size(max = 80) String governorate) {
}
