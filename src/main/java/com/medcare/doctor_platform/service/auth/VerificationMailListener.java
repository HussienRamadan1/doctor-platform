package com.medcare.doctor_platform.service.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class VerificationMailListener {

    private final VerificationMailService mailService;

    // Chosen AFTER_COMMIT so the mail leaves only when the database transaction is saved.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onVerificationCodeIssued(VerificationCodeIssuedEvent event) {
        mailService.sendVerificationCode(event.email(), event.code());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPasswordResetRequested(PasswordResetRequestedEvent event) {
        mailService.sendPasswordResetLink(event.email(), event.token());
    }
}
