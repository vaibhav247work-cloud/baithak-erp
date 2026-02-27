package com.baithak.common.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email-based notification service using Spring's JavaMailSender.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService implements NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.security.password-reset.token-expiry-minutes:15}")
    private int tokenExpiryMinutes;

    @Override
    public void sendPasswordResetToken(String recipient, String token, String userName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject("Baithak ERP — Password Reset");
            message.setText(
                    "Hello " + userName + ",\n\n" +
                    "Your password reset token is:\n\n" +
                    "    " + token + "\n\n" +
                    "This token is valid for " + tokenExpiryMinutes + " minutes.\n" +
                    "If you did not request a password reset, please ignore this email.\n\n" +
                    "— Baithak ERP"
            );
            mailSender.send(message);
            log.info("Password reset email sent to {}", recipient);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", recipient, e.getMessage(), e);
            // Do not throw — password reset should not fail if email fails
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }
}
