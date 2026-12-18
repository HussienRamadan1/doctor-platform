package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.request.UpdateDoctorProfileRequest;
import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.service.profile.DoctorProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctor")
@Tag(name = "Doctor profile", description = "Professional profile of the authenticated doctor.")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorProfileService doctorProfileService;

    @GetMapping("/profile")
    public DoctorProfileResponse getProfile(@AuthenticationPrincipal User user) {
        return doctorProfileService.getProfile(user);
    }

    @PutMapping("/profile")
    public DoctorProfileResponse updateProfile(@AuthenticationPrincipal User user,
                                               @Valid @RequestBody UpdateDoctorProfileRequest request) {
        return doctorProfileService.updateProfile(user, request);
    }
}
