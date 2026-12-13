package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.dto.request.UpdateMeRequest;
import com.medcare.doctor_platform.dto.response.UserMeResponse;

public interface UserService {

    UserMeResponse getMe(Long userId);

    UserMeResponse updateMe(Long userId, UpdateMeRequest request);
}
