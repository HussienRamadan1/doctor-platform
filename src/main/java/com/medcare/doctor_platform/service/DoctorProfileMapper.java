package com.medcare.doctor_platform.service;

import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.Specialty;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Plain response mapper. It never reads the database: the specialty comes from the loaded entity.
 */
@Component
public class DoctorProfileMapper {

    public DoctorProfileResponse toResponse(DoctorProfile profile) {
        Specialty specialty = profile.getSpecialty();
        return new DoctorProfileResponse(
                profile.getId(),
                specialty == null ? null : specialty.getId(),
                specialty == null ? null : specialty.getName(),
                profile.getLicenseNumber(),
                profile.getConsultationFee(),
                profile.getYearsExperience(),
                profile.getBiography(),
                splitLanguages(profile.getLanguages()),
                profile.getClinicAddress(),
                profile.isVerified(),
                profile.isHomeVisitsAvailable(),
                profile.getRatingAverage(),
                profile.getRatingCount());
    }

    private static List<String> splitLanguages(String languages) {
        if (languages == null || languages.isBlank()) {
            return List.of();
        }
        return Arrays.stream(languages.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}
