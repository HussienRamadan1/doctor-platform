package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdateDoctorProfileRequest;
import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.mapper.DoctorProfileMapper;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import com.medcare.doctor_platform.service.common.TextValues;
import com.medcare.doctor_platform.service.user.UserGuard;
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
public class DoctorProfileService {

    private final UserGuard userGuard;
    private final DoctorProfileRepository doctorProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorProfileMapper doctorProfileMapper;

    @Transactional(readOnly = true)
    public DoctorProfileResponse getProfile(User actor) {
        userGuard.require(actor, UserRole.DOCTOR);
        return doctorProfileMapper.toResponse(loadProfile(actor.getId()));
    }

    @Transactional
    public DoctorProfileResponse updateProfile(User actor, UpdateDoctorProfileRequest request) {
        userGuard.require(actor, UserRole.DOCTOR);
        DoctorProfile profile = loadProfile(actor.getId());

        if (request.specialtyId() != null) {
            profile.setSpecialty(specialtyRepository.findById(request.specialtyId())
                    .orElseThrow(() -> ApiException.validation("specialtyId",
                            "This specialty does not exist.")));
        }
        if (request.licenseNumber() != null) {
            profile.setLicenseNumber(TextValues.trimToNull(request.licenseNumber()));
        }
        if (request.consultationFee() != null) {
            profile.setConsultationFee(request.consultationFee());
        }
        if (request.yearsExperience() != null) {
            profile.setYearsExperience(request.yearsExperience());
        }
        if (request.biography() != null) {
            profile.setBiography(TextValues.trimToNull(request.biography()));
        }
        if (request.clinicAddress() != null) {
            profile.setClinicAddress(TextValues.trimToNull(request.clinicAddress()));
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
}
