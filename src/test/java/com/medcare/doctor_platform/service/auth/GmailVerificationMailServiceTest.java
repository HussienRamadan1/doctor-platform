package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.config.AuthProperties;
import com.medcare.doctor_platform.config.MailProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class GmailVerificationMailServiceTest {

    private JavaMailSender mailSender;
    private MailProperties mailProperties;
    private AuthProperties authProperties;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        mailProperties = new MailProperties();
        authProperties = new AuthProperties();
        authProperties.setVerificationCodeTtlMinutes(10);
        authProperties.setResetTokenTtlMinutes(30);
    }

    @Test
    void theVerificationEmailContainsTheCodeAndTheTtl() {
        service().sendVerificationCode("patient@example.com", "123456");

        SimpleMailMessage message = sentMessage();
        assertArrayEquals(new String[]{"patient@example.com"}, message.getTo());
        assertEquals("sender@gmail.com", message.getFrom());
        assertNotNull(message.getSubject());
        assertTrue(message.getText().contains("123456"));
        assertTrue(message.getText().contains("10"));
        assertTrue(message.getText().contains("رمز التحقق"));
    }

    @Test
    void theResetEmailContainsTheLinkTheTokenAndTheTtl() {
        service().sendPasswordResetLink("patient@example.com", "tok_123-abc");

        SimpleMailMessage message = sentMessage();
        assertArrayEquals(new String[]{"patient@example.com"}, message.getTo());
        assertEquals("sender@gmail.com", message.getFrom());
        assertNotNull(message.getSubject());
        assertTrue(message.getText().contains("http://localhost:3000/reset-password?token=tok_123-abc"));
        assertTrue(message.getText().contains("tok_123-abc"));
        assertTrue(message.getText().contains("30"));
        assertTrue(message.getText().contains("إعادة تعيين كلمة المرور"));
    }

    @Test
    void aCustomFromAndABaseUrlWithQueryAreUsed() {
        mailProperties.setFrom("no-reply@example.com");
        mailProperties.setResetLinkBaseUrl("http://localhost:3000/reset?lang=ar");

        service().sendPasswordResetLink("patient@example.com", "tok_123-abc");

        SimpleMailMessage message = sentMessage();
        assertEquals("no-reply@example.com", message.getFrom());
        assertTrue(message.getText().contains("http://localhost:3000/reset?lang=ar&token=tok_123-abc"));
    }

    @Test
    void aMailFailureIsLoggedAndDoesNotFailTheRequest() {
        doThrow(new MailSendException("smtp down")).when(mailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> service().sendVerificationCode("patient@example.com", "123456"));
    }

    @Test
    void aMissingUsernameOrPasswordFailsFast() {
        IllegalStateException missingUsername = assertThrows(IllegalStateException.class,
                () -> new GmailVerificationMailService(mailSender, mailProperties, authProperties,
                        "", "app-password"));
        IllegalStateException missingPassword = assertThrows(IllegalStateException.class,
                () -> new GmailVerificationMailService(mailSender, mailProperties, authProperties,
                        "sender@gmail.com", " "));

        assertTrue(missingUsername.getMessage().contains("MAIL_USERNAME"));
        assertTrue(missingUsername.getMessage().contains("MAIL_PASSWORD"));
        assertTrue(missingPassword.getMessage().contains("MAIL_USERNAME"));
        assertTrue(missingPassword.getMessage().contains("MAIL_PASSWORD"));
    }

    private GmailVerificationMailService service() {
        return new GmailVerificationMailService(mailSender, mailProperties, authProperties,
                "sender@gmail.com", "app-password");
    }

    private SimpleMailMessage sentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }
}
