package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.dto.request.ForgotPasswordRequest;
import com.medcare.doctor_platform.dto.request.LoginRequest;
import com.medcare.doctor_platform.dto.request.RegisterRequest;
import com.medcare.doctor_platform.dto.request.ResendVerificationRequest;
import com.medcare.doctor_platform.dto.request.ResetPasswordRequest;
import com.medcare.doctor_platform.dto.request.VerifyEmailRequest;
import com.medcare.doctor_platform.dto.response.LoginResponse;
import com.medcare.doctor_platform.dto.response.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    void verifyEmail(VerifyEmailRequest request);

    void resendVerification(ResendVerificationRequest request);

    LoginResponse login(LoginRequest request);

    void logout(Long userId);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}
