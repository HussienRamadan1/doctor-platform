package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdatePatientProfileRequest;
import com.medcare.doctor_platform.dto.response.PatientProfileResponse;

public interface PatientProfileService {

    PatientProfileResponse getProfile(Long userId);

    PatientProfileResponse updateProfile(Long userId, UpdatePatientProfileRequest request);
}
