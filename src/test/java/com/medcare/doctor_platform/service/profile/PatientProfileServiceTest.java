package com.medcare.doctor_platform.service.profile;

import com.medcare.doctor_platform.dto.request.UpdatePatientProfileRequest;
import com.medcare.doctor_platform.dto.response.PatientProfileResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.enums.UserRole;
import com.medcare.doctor_platform.enums.UserStatus;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class PatientProfileServiceTest {

    @Autowired
    private PatientProfileService patientProfileService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        doctorProfileRepository.deleteAll();
        patientProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void updateSavesAllEightFields() {
        PatientProfile profile = createPatient("patient-fields@example.com", "+966513000001");
        LocalDate birthDate = LocalDate.of(1990, 5, 12);

        PatientProfileResponse response = patientProfileService.updateProfile(profile.getUser(),
                new UpdatePatientProfileRequest(birthDate, "O+", "Diabetes", "Penicillin",
                        "Sara Ali", "+966513999999", "Riyadh", "منطقة الرياض"));

        assertEquals(profile.getId(), response.profileId());
        assertEquals(birthDate, response.dateOfBirth());
        assertEquals("O+", response.bloodType());
        assertEquals("Diabetes", response.chronicCondition());
        assertEquals("Penicillin", response.drugAllergy());
        assertEquals("Sara Ali", response.emergencyContactName());
        assertEquals("+966513999999", response.emergencyContactPhone());
        assertEquals("Riyadh", response.city());
        assertEquals("منطقة الرياض", response.governorate());
    }

    @Test
    void nullFieldsKeepTheSavedValues() {
        PatientProfile profile = createPatient("patient-keep@example.com", "+966513000002");

        patientProfileService.updateProfile(profile.getUser(),
                new UpdatePatientProfileRequest(LocalDate.of(2000, 1, 1), "A-", "Asthma", null, null, null, "Jeddah", "Makkah"));
        PatientProfileResponse response = patientProfileService.updateProfile(profile.getUser(),
                new UpdatePatientProfileRequest(null, null, null, "Peanuts", null, null, null, null));

        assertEquals(LocalDate.of(2000, 1, 1), response.dateOfBirth());
        assertEquals("A-", response.bloodType());
        assertEquals("Asthma", response.chronicCondition());
        assertEquals("Peanuts", response.drugAllergy());
        assertEquals("Jeddah", response.city());
        assertEquals("Makkah", response.governorate());
    }

    @Test
    void aDoctorCannotReadOrUpdateTheProfile() {
        User doctor = createUser("doctor-blocked@example.com", "+966513000003", UserRole.DOCTOR);
        doctorProfileRepository.save(DoctorProfile.builder().user(doctor).build());

        ApiException readError = assertThrows(ApiException.class,
                () -> patientProfileService.getProfile(doctor));
        ApiException updateError = assertThrows(ApiException.class,
                () -> patientProfileService.updateProfile(doctor,
                        new UpdatePatientProfileRequest(null, "O+", null, null, null, null, null, null)));

        assertEquals(HttpStatus.FORBIDDEN, readError.getStatus());
        assertEquals(HttpStatus.FORBIDDEN, updateError.getStatus());
    }

    @Test
    void aPatientWithoutAProfileGets404() {
        User patient = createUser("patient-no-profile@example.com", "+966513000004", UserRole.PATIENT);

        ApiException error = assertThrows(ApiException.class,
                () -> patientProfileService.getProfile(patient));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void textFieldsAreTrimmedAndBlankBecomesNull() {
        PatientProfile profile = createPatient("patient-trim@example.com", "+966513000005");
        patientProfileService.updateProfile(profile.getUser(),
                new UpdatePatientProfileRequest(null, null, null, null, null, "+966513999999", null, null));

        PatientProfileResponse response = patientProfileService.updateProfile(profile.getUser(),
                new UpdatePatientProfileRequest(null, "  O-  ", "   ", "  Milk  ", null, "", null, "  "));

        assertEquals("O-", response.bloodType());
        assertNull(response.chronicCondition());
        assertEquals("Milk", response.drugAllergy());
        assertNull(response.emergencyContactPhone());
        assertNull(response.governorate());
    }

    private PatientProfile createPatient(String email, String phone) {
        User user = createUser(email, phone, UserRole.PATIENT);
        return patientProfileRepository.save(PatientProfile.builder().user(user).build());
    }

    private User createUser(String email, String phone, UserRole role) {
        return userRepository.save(User.builder()
                .fullName("Patient Test")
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
