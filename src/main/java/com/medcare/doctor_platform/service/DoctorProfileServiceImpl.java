package com.medcare.doctor_platform.service;

import com.medcare.doctor_platform.dto.request.UpdateDoctorProfileRequest;
import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DoctorProfileServiceImpl implements DoctorProfileService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorProfileMapper doctorProfileMapper;

    @Override
    @Transactional(readOnly = true)
    public DoctorProfileResponse getProfile(Long userId) {
        return doctorProfileMapper.toResponse(loadProfile(userId));
    }

    @Override
    @Transactional
    public DoctorProfileResponse updateProfile(Long userId, UpdateDoctorProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                        "Authentication is required."));
        if (user.getRole() != UserRole.DOCTOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Only doctors can change this profile.");
        }

        DoctorProfile profile = loadProfile(userId);

        if (request.specialtyId() != null) {
            profile.setSpecialty(specialtyRepository.findById(request.specialtyId())
                    .orElseThrow(() -> ApiException.validation("specialtyId",
                            "This specialty does not exist.")));
        }
        if (request.licenseNumber() != null) {
            profile.setLicenseNumber(trimToNull(request.licenseNumber()));
        }
        if (request.consultationFee() != null) {
            profile.setConsultationFee(request.consultationFee());
        }
        if (request.yearsExperience() != null) {
            profile.setYearsExperience(request.yearsExperience());
        }
        if (request.biography() != null) {
            profile.setBiography(trimToNull(request.biography()));
        }
        if (request.clinicAddress() != null) {
            profile.setClinicAddress(trimToNull(request.clinicAddress()));
        }
        if (request.languages() != null) {
            profile.setLanguages(joinLanguages(request.languages()));
        }

        return doctorProfileMapper.toResponse(profile);
    }

    private DoctorProfile loadProfile(Long userId) {
        return doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND",
                        "The doctor profile was not found."));
    }

    private static String joinLanguages(List<String> languages) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String language : languages) {
            String value = language.trim().toLowerCase(Locale.ROOT);
            if (!value.isEmpty()) {
                normalized.add(value);
            }
        }
        return normalized.isEmpty() ? null : String.join(", ", normalized);
    }

    private static String trimToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
