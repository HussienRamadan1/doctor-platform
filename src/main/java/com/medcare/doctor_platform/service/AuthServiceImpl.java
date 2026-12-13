package com.medcare.doctor_platform.service;

import com.medcare.doctor_platform.config.AuthProperties;
import com.medcare.doctor_platform.config.JwtService;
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
import com.medcare.doctor_platform.exception.ApiErrorResponse;
import com.medcare.doctor_platform.exception.ApiException;
import com.medcare.doctor_platform.repository.DoctorProfileRepository;
import com.medcare.doctor_platform.repository.PatientProfileRepository;
import com.medcare.doctor_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthProperties authProperties;
    private final ApplicationEventPublisher eventPublisher;
    private final VerificationAttemptService verificationAttemptService;
    private final ProfileIdResolver profileIdResolver;
    private final UserSummaryMapper userSummaryMapper;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (!Boolean.TRUE.equals(request.acceptTerms())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "TERMS_NOT_ACCEPTED",
                    "The terms must be accepted.");
        }
        if (request.role() == UserRole.ADMIN) {
            throw fieldValidation("role", "Admin accounts are not created through this endpoint.");
        }
        String email = normalizeEmail(request.email());
        String phone = request.phone().trim();
        if (userRepository.existsByEmail(email)) {
            throw fieldValidation("email", "This email is already registered.");
        }
        if (userRepository.existsByPhone(phone)) {
            throw fieldValidation("phone", "This phone is already registered.");
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .phone(phone)
                .role(request.role())
                .status(UserStatus.ACTIVE)
                .emailVerified(false)
                .verificationAttempts(0)
                .tokenVersion(0)
                .termsAcceptedAt(LocalDateTime.now())
                .termsVersion(authProperties.getTermsVersion())
                .visitNotifications(true)
                .marketingNotifications(false)
                .locationSharingAllowed(false)
                .build();
        User saved = userRepository.save(user);

        Long profileId = createRoleProfile(saved);

        String code = generateVerificationCode();
        applyFreshVerificationCode(saved, code);
        userRepository.save(saved);

        // Published inside the transaction so the AFTER_COMMIT listener sends the code after the save.
        eventPublisher.publishEvent(new VerificationCodeIssuedEvent(saved.getEmail(), code));

        return userSummaryMapper.toRegisterResponse(saved, profileId);
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(this::invalidVerificationCode);
        if (user.isEmailVerified()) {
            return;
        }
        if (user.getVerificationCodeHash() == null
                || user.getVerificationAttempts() >= authProperties.getMaxVerificationAttempts()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CODE_INVALIDATED",
                    "This code is no longer valid. Request a new code.");
        }
        LocalDateTime expiresAt = user.getVerificationCodeExpiresAt();
        if (expiresAt == null || expiresAt.isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CODE_EXPIRED",
                    "This code has expired. Request a new code.");
        }
        if (!passwordEncoder.matches(request.code(), user.getVerificationCodeHash())) {
            verificationAttemptService.recordFailedAttempt(user.getId());
            throw invalidVerificationCode();
        }
        user.setEmailVerified(true);
        user.setVerificationAttempts(0);
        user.setVerificationCodeHash(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resendVerification(ResendVerificationRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email())).orElse(null);
        if (user == null || user.isEmailVerified()) {
            return;
        }
        LocalDateTime sentAt = user.getVerificationCodeSentAt();
        LocalDateTime now = LocalDateTime.now();
        if (sentAt != null && sentAt.plusSeconds(authProperties.getVerificationResendCooldownSeconds()).isAfter(now)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "RESEND_TOO_SOON",
                    "Wait before you request a new code.");
        }
        String code = generateVerificationCode();
        applyFreshVerificationCode(user, code);
        userRepository.save(user);
        eventPublisher.publishEvent(new VerificationCodeIssuedEvent(user.getEmail(), code));
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "ACCOUNT_SUSPENDED",
                    "This account is suspended.");
        }
        boolean rememberMe = Boolean.TRUE.equals(request.rememberMe());
        JwtService.IssuedToken issued = jwtService.issue(user, rememberMe);
        return userSummaryMapper.toLoginResponse(user, profileIdResolver.resolve(user),
                issued.token(), issued.expiresAt());
    }

    @Override
    @Transactional
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                        "Authentication is required."));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email())).orElse(null);
        if (user == null || user.getStatus() != UserStatus.ACTIVE) {
            return;
        }
        String token = generateResetToken();
        user.setPasswordResetTokenHash(sha256Hex(token));
        user.setPasswordResetExpiresAt(LocalDateTime.now()
                .plusMinutes(authProperties.getResetTokenTtlMinutes()));
        userRepository.save(user);
        eventPublisher.publishEvent(new PasswordResetRequestedEvent(user.getEmail(), token));
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw fieldValidation("confirmPassword", "The two passwords are not equal.");
        }
        if (request.newPassword().length() < authProperties.getMinPasswordLength()) {
            throw fieldValidation("newPassword",
                    "The password must have at least " + authProperties.getMinPasswordLength() + " characters.");
        }
        String tokenHash = sha256Hex(request.token());
        User user = userRepository.findByPasswordResetTokenHash(tokenHash)
                .orElseThrow(this::invalidResetToken);
        if (user.getPasswordResetExpiresAt() == null
                || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())) {
            throw invalidResetToken();
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
    }

    private Long createRoleProfile(User user) {
        if (user.getRole() == UserRole.PATIENT) {
            return patientProfileRepository
                    .save(PatientProfile.builder().user(user).build())
                    .getId();
        }
        if (user.getRole() == UserRole.DOCTOR) {
            return doctorProfileRepository
                    .save(DoctorProfile.builder().user(user).isVerified(false).build())
                    .getId();
        }
        return null;
    }

    private void applyFreshVerificationCode(User user, String code) {
        LocalDateTime now = LocalDateTime.now();
        user.setVerificationCodeHash(passwordEncoder.encode(code));
        user.setVerificationCodeExpiresAt(now.plusMinutes(authProperties.getVerificationCodeTtlMinutes()));
        user.setVerificationCodeSentAt(now);
        user.setVerificationAttempts(0);
    }

    private ApiException invalidVerificationCode() {
        return new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CODE", "The verification code is not correct.");
    }

    private ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                "The email or the password is not correct.");
    }

    private ApiException invalidResetToken() {
        return new ApiException(HttpStatus.BAD_REQUEST, "INVALID_RESET_TOKEN",
                "This reset token is not valid or has expired.");
    }

    private ApiException fieldValidation(String field, String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", message,
                List.of(new ApiErrorResponse.FieldError(field, message)));
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String generateVerificationCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private static String generateResetToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available.", ex);
        }
    }
}
