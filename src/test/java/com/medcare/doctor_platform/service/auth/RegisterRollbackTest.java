package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.dto.request.RegisterRequest;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class RegisterRollbackTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private PatientProfileRepository patientProfileRepository;

    @Test
    void registerRollsBackTheUserWhenTheProfileSaveFails() {
        when(patientProfileRepository.save(any(PatientProfile.class)))
                .thenThrow(new IllegalStateException("profile save failed"));

        RegisterRequest request = new RegisterRequest("Sara Hassan", "rollback@example.com", "Password123",
                "+966500000100", UserRole.PATIENT, true);

        assertThrows(IllegalStateException.class, () -> authService.register(request));
        assertEquals(0L, userRepository.count(), "no user row may remain after a rollback");
    }
}
