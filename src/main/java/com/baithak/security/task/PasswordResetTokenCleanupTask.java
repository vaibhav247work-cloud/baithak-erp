package com.baithak.security.task;

import com.baithak.security.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Scheduled task to clean up expired password reset tokens from the database.
 * Runs every hour. Deletes all tokens whose expiresAt is in the past.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetTokenCleanupTask {

    private final PasswordResetTokenRepository resetTokenRepository;

    /**
     * Delete expired password reset tokens every hour.
     * Cron: second=0, minute=0, every hour, every day.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("Running expired password reset token cleanup at {}", now);

        try {
            resetTokenRepository.deleteExpiredTokens(now);
            log.info("Expired password reset tokens cleaned up successfully");
        } catch (Exception e) {
            log.error("Failed to clean up expired password reset tokens: {}", e.getMessage(), e);
        }
    }
}
