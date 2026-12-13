package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.dto.request.ForgotPasswordRequest;
import com.medcare.doctor_platform.dto.request.LoginRequest;
import com.medcare.doctor_platform.dto.request.RegisterRequest;
import com.medcare.doctor_platform.dto.request.ResendVerificationRequest;
import com.medcare.doctor_platform.dto.request.ResetPasswordRequest;
import com.medcare.doctor_platform.dto.request.VerifyEmailRequest;
import com.medcare.doctor_platform.dto.response.LoginResponse;
import com.medcare.doctor_platform.dto.response.RegisterResponse;
import com.medcare.doctor_platform.entity.DoctorProfile;
import com.medcare.doctor_platform.entity.PatientProfile;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.entity.UserRole;
import com.medcare.doctor_platform.entity.UserStatus;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private VerificationMailService mailService;

    @BeforeEach
    void cleanDatabase() {
        patientProfileRepository.deleteAll();
        doctorProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesExactlyOnePatientProfile() {
        RegisterResponse response = authService.register(patientRequest("patient1@example.com", "+966500000001"));

        Optional<PatientProfile> profile = patientProfileRepository.findByUserId(response.userId());
        assertTrue(profile.isPresent(), "the patient profile must exist");
        assertEquals(profile.get().getId(), response.profileId());
        assertEquals(response.userId(), profile.get().getUser().getId());
        assertEquals(0L, doctorProfileRepository.count());
    }

    @Test
    void registerCreatesDoctorProfileThatIsNotVerified() {
        RegisterResponse response = authService.register(doctorRequest("doctor1@example.com", "+966500000002"));

        Optional<DoctorProfile> profile = doctorProfileRepository.findByUserId(response.userId());
        assertTrue(profile.isPresent(), "the doctor profile must exist");
        assertFalse(profile.get().isVerified());
        assertFalse(profile.get().isHomeVisitsAvailable());
        assertEquals(0, BigDecimal.ZERO.compareTo(profile.get().getRatingAverage()));
        assertEquals(0, profile.get().getRatingCount());
        assertEquals(0L, patientProfileRepository.count());
    }

    @Test
    void registerRejectsAdminRoleAndSavesNothing() {
        ApiException error = assertThrows(ApiException.class,
                () -> authService.register(adminRequest("admin1@example.com", "+966500000003")));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());
        assertEquals("VALIDATION_ERROR", error.getCode());
        assertEquals(0L, userRepository.count());
        assertEquals(0L, patientProfileRepository.count());
        assertEquals(0L, doctorProfileRepository.count());
    }

    @Test
    void registerRequiresAcceptedTerms() {
        RegisterRequest request = new RegisterRequest("Sara Hassan", "patient2@example.com", "Password123",
                "+966500000004", UserRole.PATIENT, false);

        ApiException error = assertThrows(ApiException.class, () -> authService.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("TERMS_NOT_ACCEPTED", error.getCode());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        authService.register(patientRequest("dup@example.com", "+966500000005"));

        ApiException error = assertThrows(ApiException.class,
                () -> authService.register(patientRequest("dup@example.com", "+966500000006")));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());
        assertEquals("email", error.getFieldErrors().get(0).field());
        assertEquals(1L, userRepository.count());
    }

    @Test
    void registerRejectsDuplicatePhone() {
        authService.register(patientRequest("phone1@example.com", "+966500000007"));

        ApiException error = assertThrows(ApiException.class,
                () -> authService.register(patientRequest("phone2@example.com", "+966500000007")));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());
        assertEquals("phone", error.getFieldErrors().get(0).field());
    }

    @Test
    void registerStoresBcryptPasswordAndSendsCodeAfterCommit() {
        authService.register(patientRequest("hash@example.com", "+966500000008"));

        User user = userRepository.findByEmail("hash@example.com").orElseThrow();
        assertTrue(user.getPasswordHash().startsWith("$2"));
        assertFalse(user.isEmailVerified());
        assertNotNull(user.getVerificationCodeHash());
        assertTrue(user.isVisitNotifications());
        assertFalse(user.isMarketingNotifications());
        verify(mailService).sendVerificationCode(eq("hash@example.com"), anyString());
    }

    @Test
    void everyPatientAndDoctorUserHasExactlyOneProfile() {
        authService.register(patientRequest("count1@example.com", "+966500000009"));
        authService.register(doctorRequest("count2@example.com", "+966500000010"));

        assertEquals(userRepository.countByRole(UserRole.PATIENT), patientProfileRepository.count());
        assertEquals(userRepository.countByRole(UserRole.DOCTOR), doctorProfileRepository.count());
        assertEquals(2L, userRepository.count());
    }

    @Test
    void verifyEmailMarksTheEmailAsVerified() {
        authService.register(patientRequest("verify1@example.com", "+966500000011"));
        String code = capturedCode("verify1@example.com");

        authService.verifyEmail(new VerifyEmailRequest("verify1@example.com", code));

        User user = userRepository.findByEmail("verify1@example.com").orElseThrow();
        assertTrue(user.isEmailVerified());
        assertEquals(0, user.getVerificationAttempts());
        assertNull(user.getVerificationCodeHash());
    }

    @Test
    void wrongCodeIncrementsTheAttemptCounter() {
        authService.register(patientRequest("verify2@example.com", "+966500000012"));
        capturedCode("verify2@example.com");

        assertThrows(ApiException.class,
                () -> authService.verifyEmail(new VerifyEmailRequest("verify2@example.com", "000000")));

        User user = userRepository.findByEmail("verify2@example.com").orElseThrow();
        assertFalse(user.isEmailVerified());
        assertEquals(1, user.getVerificationAttempts());
    }

    @Test
    void fifthWrongAttemptInvalidatesTheCode() {
        authService.register(patientRequest("verify3@example.com", "+966500000013"));
        String correctCode = capturedCode("verify3@example.com");

        for (int attempt = 1; attempt <= 5; attempt++) {
            String wrong = attempt == 5 ? "999999" : "000000";
            assertThrows(ApiException.class,
                    () -> authService.verifyEmail(new VerifyEmailRequest("verify3@example.com", wrong)));
        }

        User user = userRepository.findByEmail("verify3@example.com").orElseThrow();
        assertEquals(5, user.getVerificationAttempts());
        assertNull(user.getVerificationCodeHash());

        ApiException error = assertThrows(ApiException.class,
                () -> authService.verifyEmail(new VerifyEmailRequest("verify3@example.com", correctCode)));
        assertEquals("CODE_INVALIDATED", error.getCode());
    }

    @Test
    void expiredCodeIsRejected() {
        authService.register(patientRequest("verify4@example.com", "+966500000014"));
        String code = capturedCode("verify4@example.com");
        User user = userRepository.findByEmail("verify4@example.com").orElseThrow();
        user.setVerificationCodeExpiresAt(LocalDateTime.now().minusMinutes(1));
        userRepository.save(user);

        ApiException error = assertThrows(ApiException.class,
                () -> authService.verifyEmail(new VerifyEmailRequest("verify4@example.com", code)));
        assertEquals("CODE_EXPIRED", error.getCode());
    }

    @Test
    void resendBeforeTheCooldownIsRejected() {
        authService.register(patientRequest("resend1@example.com", "+966500000015"));

        ApiException error = assertThrows(ApiException.class,
                () -> authService.resendVerification(new ResendVerificationRequest("resend1@example.com")));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatus());
        assertEquals("RESEND_TOO_SOON", error.getCode());
    }

    @Test
    void resendAfterTheCooldownIssuesANewCode() {
        authService.register(patientRequest("resend2@example.com", "+966500000016"));
        User user = userRepository.findByEmail("resend2@example.com").orElseThrow();
        user.setVerificationCodeSentAt(LocalDateTime.now().minusSeconds(61));
        userRepository.save(user);

        authService.resendVerification(new ResendVerificationRequest("resend2@example.com"));
        String newCode = capturedCode("resend2@example.com");

        authService.verifyEmail(new VerifyEmailRequest("resend2@example.com", newCode));
        assertTrue(userRepository.findByEmail("resend2@example.com").orElseThrow().isEmailVerified());
    }

    @Test
    void loginReturnsTheProfileIdOfThePatient() {
        RegisterResponse registration = authService.register(patientRequest("login1@example.com", "+966500000017"));

        LoginResponse login = authService.login(
                new LoginRequest("login1@example.com", "Password123", false));

        assertNotNull(login.accessToken());
        assertEquals(registration.userId(), login.userId());
        assertEquals(registration.profileId(), login.profileId());
        assertEquals(UserRole.PATIENT, login.role());
    }

    @Test
    void loginReturnsDoctorProfileId() {
        RegisterResponse registration = authService.register(doctorRequest("login2@example.com", "+966500000018"));

        LoginResponse login = authService.login(
                new LoginRequest("login2@example.com", "Password123", true));

        assertEquals(registration.profileId(), login.profileId());
    }

    @Test
    void adminLoginHasNoProfileId() {
        createAdmin("admin.login@example.com", "+966500000019");

        LoginResponse login = authService.login(
                new LoginRequest("admin.login@example.com", "Password123", false));

        assertNull(login.profileId());
        assertEquals(UserRole.ADMIN, login.role());
    }

    @Test
    void loginWithWrongPasswordIsRejected() {
        authService.register(patientRequest("login3@example.com", "+966500000020"));

        ApiException error = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("login3@example.com", "WrongPassword1", false)));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
        assertEquals("INVALID_CREDENTIALS", error.getCode());
    }

    @Test
    void suspendedUserCannotLogin() {
        authService.register(patientRequest("login4@example.com", "+966500000021"));
        User user = userRepository.findByEmail("login4@example.com").orElseThrow();
        user.setStatus(UserStatus.SUSPENDED);
        userRepository.save(user);

        ApiException error = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("login4@example.com", "Password123", false)));
        assertEquals("ACCOUNT_SUSPENDED", error.getCode());
    }

    @Test
    void logoutIncrementsTheTokenVersion() {
        RegisterResponse registration = authService.register(patientRequest("logout1@example.com", "+966500000022"));

        authService.logout(registration.userId());

        assertEquals(1, userRepository.findById(registration.userId()).orElseThrow().getTokenVersion());
    }

    @Test
    void forgotPasswordIsSilentForAnUnknownEmail() {
        authService.forgotPassword(new ForgotPasswordRequest("nobody@example.com"));

        verify(mailService, never()).sendPasswordResetLink(anyString(), anyString());
    }

    @Test
    void resetPasswordWorksOnceAndInvalidatesTheOldTokenVersion() {
        authService.register(patientRequest("reset1@example.com", "+966500000023"));
        authService.forgotPassword(new ForgotPasswordRequest("reset1@example.com"));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendPasswordResetLink(eq("reset1@example.com"), token.capture());
        String resetToken = token.getValue();

        authService.resetPassword(new ResetPasswordRequest(resetToken, "NewPassword123", "NewPassword123"));

        User user = userRepository.findByEmail("reset1@example.com").orElseThrow();
        assertNull(user.getPasswordResetTokenHash());
        assertEquals(1, user.getTokenVersion());
        assertTrue(passwordEncoder.matches("NewPassword123", user.getPasswordHash()));

        ApiException error = assertThrows(ApiException.class,
                () -> authService.resetPassword(new ResetPasswordRequest(resetToken, "Other12345", "Other12345")));
        assertEquals("INVALID_RESET_TOKEN", error.getCode());
    }

    @Test
    void resetPasswordRejectsAMismatch() {
        authService.register(patientRequest("reset2@example.com", "+966500000024"));
        authService.forgotPassword(new ForgotPasswordRequest("reset2@example.com"));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendPasswordResetLink(eq("reset2@example.com"), token.capture());

        ApiException error = assertThrows(ApiException.class,
                () -> authService.resetPassword(new ResetPasswordRequest(token.getValue(), "Password123", "Password456")));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());
        assertEquals("confirmPassword", error.getFieldErrors().get(0).field());
    }

    @Test
    void resetPasswordRejectsAnExpiredToken() {
        authService.register(patientRequest("reset3@example.com", "+966500000025"));
        authService.forgotPassword(new ForgotPasswordRequest("reset3@example.com"));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendPasswordResetLink(eq("reset3@example.com"), token.capture());

        User user = userRepository.findByEmail("reset3@example.com").orElseThrow();
        user.setPasswordResetExpiresAt(LocalDateTime.now().minusMinutes(1));
        userRepository.save(user);

        ApiException error = assertThrows(ApiException.class,
                () -> authService.resetPassword(
                        new ResetPasswordRequest(token.getValue(), "Password123", "Password123")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("INVALID_RESET_TOKEN", error.getCode());
    }

    private String capturedCode(String email) {
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(mailService, atLeastOnce()).sendVerificationCode(eq(email), code.capture());
        return code.getAllValues().get(code.getAllValues().size() - 1);
    }

    private void createAdmin(String email, String phone) {
        User admin = User.builder()
                .fullName("System Admin")
                .email(email)
                .passwordHash(passwordEncoder.encode("Password123"))
                .phone(phone)
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .visitNotifications(true)
                .build();
        userRepository.save(admin);
    }

    private RegisterRequest patientRequest(String email, String phone) {
        return new RegisterRequest("Sara Hassan", email, "Password123", phone, UserRole.PATIENT, true);
    }

    private RegisterRequest doctorRequest(String email, String phone) {
        return new RegisterRequest("Omar Khaled", email, "Password123", phone, UserRole.DOCTOR, true);
    }

    private RegisterRequest adminRequest(String email, String phone) {
        return new RegisterRequest("System Admin", email, "Password123", phone, UserRole.ADMIN, true);
    }
}
