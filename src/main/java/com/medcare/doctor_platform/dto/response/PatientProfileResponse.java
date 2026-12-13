package com.medcare.doctor_platform.dto.response;

import java.time.LocalDate;

public record PatientProfileResponse(
        Long profileId,
        LocalDate dateOfBirth,
        String bloodType,
        String chronicCondition,
        String drugAllergy,
        String emergencyContactName,
        String emergencyContactPhone,
        String city,
        String governorate) {
}
