package com.medcare.doctor_platform.service.auth;

import com.medcare.doctor_platform.config.AuthProperties;
import com.medcare.doctor_platform.config.MailProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

// Default provider: it sends real mail through Gmail SMTP and needs MAIL_USERNAME and MAIL_PASSWORD.
@Slf4j
@Service
@Profile("!test")
public class GmailVerificationMailService implements VerificationMailService {

    private static final String DEFAULT_RESET_LINK_BASE_URL = "http://localhost:3000/reset-password";

    private final JavaMailSender mailSender;
    private final AuthProperties authProperties;
    private final String from;
    private final String resetLinkBaseUrl;

    public GmailVerificationMailService(JavaMailSender mailSender,
                                        MailProperties mailProperties,
                                        AuthProperties authProperties,
                                        @Value("${spring.mail.username:}") String username,
                                        @Value("${spring.mail.password:}") String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalStateException("Sending mail requires MAIL_USERNAME and MAIL_PASSWORD.");
        }
        this.mailSender = mailSender;
        this.authProperties = authProperties;
        this.from = StringUtils.hasText(mailProperties.getFrom()) ? mailProperties.getFrom().trim() : username.trim();
        this.resetLinkBaseUrl = StringUtils.hasText(mailProperties.getResetLinkBaseUrl())
                ? mailProperties.getResetLinkBaseUrl().trim()
                : DEFAULT_RESET_LINK_BASE_URL;
    }

    @Override
    public void sendVerificationCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("رمز التحقق من حسابك في عناية");
        message.setText("""
                مرحبًا،

                رمز التحقق الخاص بك هو: %s
                الرمز صالح لمدة %d دقيقة.

                إذا لم تطلب إنشاء حساب في عناية فتجاهل هذه الرسالة.
                """.formatted(code, authProperties.getVerificationCodeTtlMinutes()));
        send(message);
    }

    @Override
    public void sendPasswordResetLink(String email, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("إعادة تعيين كلمة المرور لحسابك في عناية");
        message.setText("""
                مرحبًا،

                لإعادة تعيين كلمة المرور استخدم الرابط التالي:
                %s

                أو استخدم الرمز التالي: %s
                صلاحية الرابط والرمز %d دقيقة.

                إذا لم تطلب إعادة تعيين كلمة المرور فتجاهل هذه الرسالة.
                """.formatted(resetLink(token), token, authProperties.getResetTokenTtlMinutes()));
        send(message);
    }

    private String resetLink(String token) {
        String separator = resetLinkBaseUrl.contains("?") ? "&" : "?";
        return resetLinkBaseUrl + separator + "token=" + token;
    }

    private void send(SimpleMailMessage message) {
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            String recipient = message.getTo() == null ? "" : String.join(", ", message.getTo());
            log.error("Failed to send email to {}: {}", recipient, ex.getMessage());
        }
    }
}
