package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdateDoctorProfileRequest;
import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;

public interface DoctorProfileService {

    DoctorProfileResponse getProfile(Long userId);

    DoctorProfileResponse updateProfile(Long userId, UpdateDoctorProfileRequest request);
}
