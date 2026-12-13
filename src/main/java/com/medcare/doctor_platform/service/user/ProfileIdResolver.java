package com.medcare.doctor_platform.service.user;

import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProfileIdResolver {

    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public Long resolve(User user) {
        return switch (user.getRole()) {
            case PATIENT -> patientProfileRepository.findByUserId(user.getId())
                    .map(profile -> profile.getId())
                    .orElse(null);
            case DOCTOR -> doctorProfileRepository.findByUserId(user.getId())
                    .map(profile -> profile.getId())
                    .orElse(null);
            case ADMIN -> null;
        };
    }
}
