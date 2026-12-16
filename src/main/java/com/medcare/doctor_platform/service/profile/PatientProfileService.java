package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdatePatientProfileRequest;
import com.medcare.doctor_platform.dto.response.PatientProfileResponse;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.mapper.PatientProfileMapper;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.service.common.TextValues;
import com.medcare.doctor_platform.service.user.UserGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientProfileService {

    private final UserGuard userGuard;
    private final PatientProfileRepository patientProfileRepository;
    private final PatientProfileMapper patientProfileMapper;

    @Transactional(readOnly = true)
    public PatientProfileResponse getProfile(User actor) {
        userGuard.require(actor, UserRole.PATIENT);
        return patientProfileMapper.toResponse(loadProfile(actor.getId()));
    }

    @Transactional
    public PatientProfileResponse updateProfile(User actor, UpdatePatientProfileRequest request) {
        userGuard.require(actor, UserRole.PATIENT);
        PatientProfile profile = loadProfile(actor.getId());

        if (request.dateOfBirth() != null) {
            profile.setDateOfBirth(request.dateOfBirth());
        }
        if (request.bloodType() != null) {
            profile.setBloodType(TextValues.trimToNull(request.bloodType()));
        }
        if (request.chronicCondition() != null) {
            profile.setChronicCondition(TextValues.trimToNull(request.chronicCondition()));
        }
        if (request.drugAllergy() != null) {
            profile.setDrugAllergy(TextValues.trimToNull(request.drugAllergy()));
        }
        if (request.emergencyContactName() != null) {
            profile.setEmergencyContactName(TextValues.trimToNull(request.emergencyContactName()));
        }
        if (request.emergencyContactPhone() != null) {
            profile.setEmergencyContactPhone(TextValues.trimToNull(request.emergencyContactPhone()));
        }
        if (request.city() != null) {
            profile.setCity(TextValues.trimToNull(request.city()));
        }
        if (request.governorate() != null) {
            profile.setGovernorate(TextValues.trimToNull(request.governorate()));
        }

        return patientProfileMapper.toResponse(profile);
    }

    private PatientProfile loadProfile(Long userId) {
        return patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND",
                        "The patient profile was not found."));
    }
}
