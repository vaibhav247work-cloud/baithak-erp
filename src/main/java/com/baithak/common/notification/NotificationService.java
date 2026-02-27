package com.baithak.common.notification;

/**
 * Abstraction for sending notifications. Implementations handle
 * specific delivery channels (email, WhatsApp, SMS, etc.).
 */
public interface NotificationService {

    /**
     * Send a password reset token to the user.
     *
     * @param recipient the user's email or phone number
     * @param token     the password reset token
     * @param userName  the user's display name
     */
    void sendPasswordResetToken(String recipient, String token, String userName);

    /**
     * The channel this service handles.
     */
    NotificationChannel getChannel();
}
