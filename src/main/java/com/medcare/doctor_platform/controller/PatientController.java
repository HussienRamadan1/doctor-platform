package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.request.UpdatePatientProfileRequest;
import com.medcare.doctor_platform.dto.response.PatientProfileResponse;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.service.profile.PatientProfileService;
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
@RequestMapping("/api/patients/me")
@Tag(name = "Patient profile", description = "Medical profile of the authenticated patient.")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class PatientController {

    private final PatientProfileService patientProfileService;

    @GetMapping("/medical-profile")
    public PatientProfileResponse getMedicalProfile(@AuthenticationPrincipal User user) {
        return patientProfileService.getProfile(user);
    }

    @PutMapping("/medical-profile")
    public PatientProfileResponse updateMedicalProfile(@AuthenticationPrincipal User user,
                                                       @Valid @RequestBody UpdatePatientProfileRequest request) {
        return patientProfileService.updateProfile(user, request);
    }
}
