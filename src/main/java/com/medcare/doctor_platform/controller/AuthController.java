package com.medcare.doctor_platform.controller;

import com.medcare.doctor_platform.dto.request.ForgotPasswordRequest;
import com.medcare.doctor_platform.dto.request.LoginRequest;
import com.medcare.doctor_platform.dto.request.RegisterRequest;
import com.medcare.doctor_platform.dto.request.ResendVerificationRequest;
import com.medcare.doctor_platform.dto.request.ResetPasswordRequest;
import com.medcare.doctor_platform.dto.request.VerifyEmailRequest;
import com.medcare.doctor_platform.dto.response.AuthMessageResponse;
import com.medcare.doctor_platform.dto.response.LoginResponse;
import com.medcare.doctor_platform.dto.response.RegisterResponse;
import com.medcare.doctor_platform.entity.User;
import com.medcare.doctor_platform.service.auth.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, email verification, login, logout and password reset.")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/verify-email")
    public AuthMessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request);
        return new AuthMessageResponse("The email is verified.");
    }

    @PostMapping("/resend-verification")
    public AuthMessageResponse resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        authService.resendVerification(request);
        return new AuthMessageResponse("If the account needs a code, a new code was sent.");
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    public AuthMessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return new AuthMessageResponse("If the email is registered, a reset link was sent.");
    }

    @PostMapping("/reset-password")
    public AuthMessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return new AuthMessageResponse("The password was changed.");
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    public AuthMessageResponse logout(@AuthenticationPrincipal User user) {
        authService.logout(user.getId());
        return new AuthMessageResponse("The session was closed.");
    }
}
