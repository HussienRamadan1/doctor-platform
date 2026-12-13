package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdatePatientProfileRequest;
import com.medcare.doctor_platform.dto.response.PatientProfileResponse;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.service.common.TextValues;
import com.medcare.doctor_platform.service.user.UserGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientProfileServiceImpl implements PatientProfileService {

    private final UserGuard userGuard;
    private final PatientProfileRepository patientProfileRepository;
    private final PatientProfileMapper patientProfileMapper;

    @Override
    @Transactional(readOnly = true)
    public PatientProfileResponse getProfile(Long userId) {
        userGuard.require(userId, UserRole.PATIENT);
        return patientProfileMapper.toResponse(loadProfile(userId));
    }

    @Override
    @Transactional
    public PatientProfileResponse updateProfile(Long userId, UpdatePatientProfileRequest request) {
        userGuard.require(userId, UserRole.PATIENT);
        PatientProfile profile = loadProfile(userId);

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

        return patientProfileMapper.toResponse(profile);
    }

    private PatientProfile loadProfile(Long userId) {
        return patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND",
                        "The patient profile was not found."));
    }
}
