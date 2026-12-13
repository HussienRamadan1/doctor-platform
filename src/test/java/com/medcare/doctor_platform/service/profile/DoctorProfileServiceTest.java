package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdateDoctorProfileRequest;
import com.medcare.doctor_platform.dto.response.DoctorProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.Specialty;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.entity.UserStatus;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.SpecialtyRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class DoctorProfileServiceTest {

    @Autowired
    private DoctorProfileService doctorProfileService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        doctorProfileRepository.deleteAll();
        patientProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void updateSavesAllSevenFields() {
        DoctorProfile profile = createDoctor("doctor-fields@example.com", "+966511000001");
        Specialty specialty = specialtyRepository.findAll().get(0);

        DoctorProfileResponse response = doctorProfileService.updateProfile(profile.getUser().getId(),
                new UpdateDoctorProfileRequest(specialty.getId(), "LIC-100", new BigDecimal("150.00"), 12,
                        "طبيب عام بخبرة طويلة", List.of("arabic", "english"), "الرياض - حي النخيل"));

        assertEquals(profile.getId(), response.profileId());
        assertEquals(specialty.getId(), response.specialtyId());
        assertEquals(specialty.getName(), response.specialtyName());
        assertEquals("LIC-100", response.licenseNumber());
        assertEquals(new BigDecimal("150.00"), response.consultationFee());
        assertEquals(12, response.yearsExperience());
        assertEquals("طبيب عام بخبرة طويلة", response.biography());
        assertEquals(List.of("arabic", "english"), response.languages());
        assertEquals("الرياض - حي النخيل", response.clinicAddress());
    }

    @Test
    void nullFieldsKeepTheSavedValues() {
        DoctorProfile profile = createDoctor("doctor-keep@example.com", "+966511000002");
        Long userId = profile.getUser().getId();

        doctorProfileService.updateProfile(userId, new UpdateDoctorProfileRequest(null, "LIC-200",
                new BigDecimal("100.00"), 5, null, null, null));
        DoctorProfileResponse response = doctorProfileService.updateProfile(userId,
                new UpdateDoctorProfileRequest(null, null, null, null, "نبذة جديدة", null, null));

        assertEquals("LIC-200", response.licenseNumber());
        assertEquals(new BigDecimal("100.00"), response.consultationFee());
        assertEquals(5, response.yearsExperience());
        assertEquals("نبذة جديدة", response.biography());
    }

    @Test
    void aPatientCannotUpdateTheProfile() {
        User patient = createUser("patient-blocked@example.com", "+966511000003", UserRole.PATIENT);
        patientProfileRepository.save(PatientProfile.builder().user(patient).build());

        ApiException error = assertThrows(ApiException.class,
                () -> doctorProfileService.updateProfile(patient.getId(),
                        new UpdateDoctorProfileRequest(null, "LIC-300", null, null, null, null, null)));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
    }

    @Test
    void languagesAreNormalizedAndDeduplicated() {
        DoctorProfile profile = createDoctor("doctor-languages@example.com", "+966511000004");

        DoctorProfileResponse response = doctorProfileService.updateProfile(profile.getUser().getId(),
                new UpdateDoctorProfileRequest(null, null, null, null, null,
                        List.of(" Arabic ", "ENGLISH", "english"), null));

        assertEquals(List.of("arabic", "english"), response.languages());
        assertEquals(List.of("arabic", "english"),
                doctorProfileService.getProfile(profile.getUser().getId()).languages());
    }

    @Test
    void anUnknownSpecialtyIsRejected() {
        DoctorProfile profile = createDoctor("doctor-unknown-specialty@example.com", "+966511000006");

        ApiException error = assertThrows(ApiException.class,
                () -> doctorProfileService.updateProfile(profile.getUser().getId(),
                        new UpdateDoctorProfileRequest(999L, null, null, null, null, null, null)));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());
    }

    @Test
    void theDoctorCannotVerifyHimself() {
        DoctorProfile profile = createDoctor("doctor-not-verified@example.com", "+966511000005");

        DoctorProfileResponse response = doctorProfileService.updateProfile(profile.getUser().getId(),
                new UpdateDoctorProfileRequest(null, "LIC-400", new BigDecimal("200.00"), 20,
                        "نبذة", List.of("arabic"), "جدة"));

        assertFalse(response.verified());
        assertFalse(response.homeVisitsAvailable());
        assertEquals(0, BigDecimal.ZERO.compareTo(response.ratingAverage()));
    }

    private DoctorProfile createDoctor(String email, String phone) {
        User user = createUser(email, phone, UserRole.DOCTOR);
        return doctorProfileRepository.save(DoctorProfile.builder().user(user).isVerified(false).build());
    }

    private User createUser(String email, String phone, UserRole role) {
        return userRepository.save(User.builder()
                .fullName("Doctor Test")
                .email(email)
                .passwordHash(passwordEncoder.encode("Password123"))
                .phone(phone)
                .role(role)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .visitNotifications(true)
                .build());
    }
}
