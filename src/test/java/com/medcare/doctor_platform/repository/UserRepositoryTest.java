package com.medcare.doctor_platform.repository;

import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Test
    void userIsSavedWithTimestampsAndCanBeFoundByEmail() {
        User saved = userRepository.save(user("repo1@example.com", "+966500000200", UserRole.PATIENT));

        Optional<User> found = userRepository.findByEmail("repo1@example.com");
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertNotNull(found.get().getCreatedAt());
        assertNotNull(found.get().getUpdatedAt());
        assertTrue(found.get().isVisitNotifications());
    }

    @Test
    void duplicateEmailIsRejected() {
        userRepository.saveAndFlush(user("repo2@example.com", "+966500000201", UserRole.PATIENT));

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user("repo2@example.com", "+966500000202", UserRole.PATIENT)));
    }

    @Test
    void patientProfileIsFoundByUserIdAndPointsToTheUser() {
        User saved = userRepository.save(user("repo3@example.com", "+966500000203", UserRole.PATIENT));
        patientProfileRepository.save(PatientProfile.builder().user(saved).build());

        Optional<PatientProfile> profile = patientProfileRepository.findByUserId(saved.getId());
        assertTrue(profile.isPresent());
        assertEquals(saved.getId(), profile.get().getUser().getId());
        assertNull(profile.get().getDateOfBirth());
    }

    @Test
    void doctorProfileHasSafeDefaults() {
        User saved = userRepository.save(user("repo4@example.com", "+966500000204", UserRole.DOCTOR));
        DoctorProfile profile = doctorProfileRepository.save(DoctorProfile.builder().user(saved).build());

        DoctorProfile stored = doctorProfileRepository.findByUserId(saved.getId()).orElseThrow();
        assertEquals(profile.getId(), stored.getId());
        assertFalse(stored.isVerified());
        assertFalse(stored.isHomeVisitsAvailable());
        assertEquals(BigDecimal.ZERO, stored.getRatingAverage());
        assertEquals(0, stored.getRatingCount());
    }

    private User user(String email, String phone, UserRole role) {
        return User.builder()
                .fullName("Test User")
                .email(email)
                .passwordHash("$2a$10$abcdefghijklmnopqrstuv")
                .phone(phone)
                .role(role)
                .status(UserStatus.ACTIVE)
                .visitNotifications(true)
                .build();
    }
}
