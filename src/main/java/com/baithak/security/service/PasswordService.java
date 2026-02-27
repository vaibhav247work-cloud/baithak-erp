package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.notification.EmailNotificationService;
import com.baithak.common.notification.WhatsAppNotificationService;
import com.baithak.common.util.TokenGenerator;
import com.baithak.security.dto.ChangePasswordRequest;
import com.baithak.security.dto.ForgotPasswordRequest;
import com.baithak.security.dto.ResetPasswordRequest;
import com.baithak.security.entity.PasswordResetToken;
import com.baithak.security.entity.User;
import com.baithak.security.entity.UserCredential;
import com.baithak.security.repository.PasswordResetTokenRepository;
import com.baithak.security.repository.UserCredentialRepository;
import com.baithak.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * PasswordService — handles change-password, forgot-password, and
 * reset-password flows.
 *
 * CHANGE PASSWORD:
 * 1. Verify current password
 * 2. Validate new password != current password, confirm match
 * 3. BCrypt encode + update UserCredential
 *
 * FORGOT PASSWORD:
 * 1. Lookup user by email (no-op if not found — prevents enumeration)
 * 2. Invalidate existing unused tokens for the user
 * 3. Generate 32-char alphanumeric token, store with 15-min expiry
 * 4. Send via Email + WhatsApp
 *
 * RESET PASSWORD:
 * 1. Validate token (exists, unused, not expired)
 * 2. Validate confirm match
 * 3. BCrypt encode + update UserCredential
 * 4. Mark token used, unlock account if locked
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordService {

    private final UserRepository userRepository;
    private final UserCredentialRepository credentialRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailNotificationService emailNotificationService;
    private final WhatsAppNotificationService whatsAppNotificationService;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.security.password-reset.token-expiry-minutes:15}")
    private int tokenExpiryMinutes;

    @Value("${app.security.password-reset.token-length:32}")
    private int tokenLength;

    @Value("${app.security.password-reset.max-requests-per-day:2}")
    private int maxRequestsPerDay;

    /**
     * Change password for the currently authenticated user.
     */
    @Transactional
    public void changePassword(User currentUser, ChangePasswordRequest request) {
        // Reload user with credential
        User user = userRepository.findByEmailWithRolesAndCredential(currentUser.getEmail())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "Not Found", "User not found"));

        UserCredential credential = user.getCredential();
        if (credential == null) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error", "No credentials found for user");
        }

        // Verify current password
        if (!passwordEncoder.matches(request.currentPassword(), credential.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Bad Request", "Current password is incorrect");
        }

        // Validate confirm match
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Bad Request", "New password and confirm password do not match");
        }

        // Prevent reuse
        if (passwordEncoder.matches(request.newPassword(), credential.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Bad Request", "New password must be different from current password");
        }

        // Update password
        credential.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        credentialRepository.save(credential);

        log.info("Password changed successfully for user: {}", user.getEmail());
    }

    /**
     * Initiate forgot-password flow — generates a reset token and sends it
     * via email and WhatsApp.
     *
     * Rate limited: max {@code maxRequestsPerDay} requests per email per day.
     * Uses Redis key {@code baithak:forgot-password:rate:{email}} with TTL
     * expiring at end of current day.
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        // Rate limit check (always enforced, even for non-existent emails — prevents
        // enumeration)
        String rateLimitKey = "baithak:forgot-password:rate:" + request.email().toLowerCase();
        String currentCount = redisTemplate.opsForValue().get(rateLimitKey);

        if (currentCount != null && Integer.parseInt(currentCount) >= maxRequestsPerDay) {
            log.warn("Forgot-password rate limit exceeded for email: {}", request.email());
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too Many Requests",
                    "You can only request a password reset " + maxRequestsPerDay
                            + " times per day. Please try again tomorrow.");
        }

        Optional<User> userOpt = userRepository.findByEmail(request.email());

        if (userOpt.isEmpty()) {
            // Do not reveal that the email doesn't exist — prevents enumeration
            // Still increment rate limit to prevent brute-force email discovery
            incrementRateLimit(rateLimitKey);
            log.debug("Forgot password requested for non-existent email: {}", request.email());
            return;
        }

        User user = userOpt.get();

        // Increment rate limit counter
        incrementRateLimit(rateLimitKey);

        // Invalidate any existing unused tokens for this user
        resetTokenRepository.invalidateAllTokensForUser(user);

        // Generate token
        String token = TokenGenerator.generateAlphanumeric(tokenLength);

        // Store token with expiry
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(tokenExpiryMinutes));
        resetToken.setUsed(false);
        resetTokenRepository.save(resetToken);

        String userName = user.getFirstName() != null ? user.getFirstName() : "User";

        // Send via Email
        emailNotificationService.sendPasswordResetToken(user.getEmail(), token, userName);

        // Send via WhatsApp (stub — will use mobile number when provider is configured)
        String mobile = user.getMobile();
        if (mobile != null && !mobile.isBlank()) {
            whatsAppNotificationService.sendPasswordResetToken(mobile, token, userName);
        }

        log.info("Password reset token generated for user: {}", user.getEmail());
    }

    /**
     * Increment the daily rate limit counter for forgot-password requests.
     * Key TTL is set to expire at end of the current day (midnight).
     */
    private void incrementRateLimit(String rateLimitKey) {
        Long count = redisTemplate.opsForValue().increment(java.util.Objects.requireNonNull(rateLimitKey));
        if (count != null && count == 1L) {
            // First request today — set TTL to end of day
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime endOfDay = now.toLocalDate().atTime(LocalTime.MAX);
            long secondsUntilMidnight = ChronoUnit.SECONDS.between(now, endOfDay);
            redisTemplate.expire(java.util.Objects.requireNonNull(rateLimitKey),
                    java.util.Objects.requireNonNull(Duration.ofSeconds(Math.max(secondsUntilMidnight, 1))));
        }
    }

    /**
     * Reset password using a valid token received via email/WhatsApp.
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // Find token
        PasswordResetToken resetToken = resetTokenRepository
                .findByTokenAndUsedFalse(request.token())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.BAD_REQUEST, "Bad Request", "Invalid or already used reset token"));

        // Check expiry
        if (resetToken.isExpired()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Bad Request", "Reset token has expired. Please request a new one.");
        }

        // Validate confirm match
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Bad Request", "New password and confirm password do not match");
        }

        // Update password
        User user = resetToken.getUser();
        UserCredential credential = user.getCredential();

        if (credential == null) {
            // Load credential explicitly if lazy-loaded
            user = userRepository.findByEmailWithRolesAndCredential(user.getEmail())
                    .orElseThrow(() -> new BusinessException(
                            HttpStatus.NOT_FOUND, "Not Found", "User not found"));
            credential = user.getCredential();
        }

        credential.setPasswordHash(passwordEncoder.encode(request.newPassword()));

        // Unlock account if it was locked
        if (credential.getAccountLocked()) {
            credential.setAccountLocked(false);
            credential.setFailedLoginAttempts(0);
            log.info("Account unlocked for user: {} via password reset", user.getEmail());
        }

        credentialRepository.save(credential);

        // Mark token as used
        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        log.info("Password reset successfully for user: {}", user.getEmail());
    }
}
