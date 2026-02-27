package com.baithak.common.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * WhatsApp notification service — STUB implementation.
 *
 * This service logs the token instead of actually sending it.
 * To enable real WhatsApp delivery, integrate a provider such as:
 *   - Twilio WhatsApp API
 *   - MSG91
 *   - Gupshup
 *
 * Implementation steps:
 * 1. Add the provider's SDK/HTTP client dependency to pom.xml
 * 2. Configure API credentials in application.yml under app.notification.whatsapp
 * 3. Replace the stub logic below with actual API calls
 */
@Slf4j
@Service
public class WhatsAppNotificationService implements NotificationService {

    @Value("${app.notification.whatsapp.enabled:false}")
    private boolean enabled;

    @Override
    public void sendPasswordResetToken(String recipient, String token, String userName) {
        if (!enabled) {
            log.debug("WhatsApp notifications are disabled for recipient {} " +
                    "(configure app.notification.whatsapp to enable)", recipient);
            return;
        }

        // TODO: Replace with actual WhatsApp API call
        // Example with Twilio:
        //   twilioClient.messages().create(
        //       new MessageCreator(new PhoneNumber("whatsapp:" + recipient),
        //           new PhoneNumber("whatsapp:" + fromNumber),
        //           "Your Baithak ERP reset token: " + token));
        log.info("WhatsApp password reset token sent to {} (stub)", recipient);
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.WHATSAPP;
    }
}
