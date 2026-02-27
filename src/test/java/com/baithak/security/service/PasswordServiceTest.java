package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.notification.EmailNotificationService;
import com.baithak.common.notification.WhatsAppNotificationService;
import com.baithak.security.dto.ChangePasswordRequest;
import com.baithak.security.dto.ForgotPasswordRequest;
import com.baithak.security.dto.ResetPasswordRequest;
import com.baithak.security.entity.PasswordResetToken;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.entity.UserCredential;
import com.baithak.security.repository.PasswordResetTokenRepository;
import com.baithak.security.repository.UserCredentialRepository;
import com.baithak.security.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PasswordService — covers change, forgot, and reset flows
 * plus the rate limiting on forgot-password.
 */
@ExtendWith(MockitoExtension.class)
class PasswordServiceTest {

        @Mock
        private UserRepository userRepository;
        @Mock
        private UserCredentialRepository credentialRepository;
        @Mock
        private PasswordResetTokenRepository resetTokenRepository;
        @Mock
        private PasswordEncoder passwordEncoder;
        @Mock
        private EmailNotificationService emailNotificationService;
        @Mock
        private WhatsAppNotificationService whatsAppNotificationService;
        @Mock
        private RedisTemplate<String, String> redisTemplate;
        @Mock
        private ValueOperations<String, String> valueOperations;

        @InjectMocks
        private PasswordService passwordService;

        private User testUser;
        private UserCredential testCredential;

        @BeforeEach
        void setUp() throws Exception {
                // Set @Value fields via reflection
                setField("tokenExpiryMinutes", 15);
                setField("tokenLength", 32);
                setField("maxRequestsPerDay", 2);

                // Set up test user
                testUser = new User();
                testUser.setUserId(1);
                testUser.setEmail("user@baithak.com");
                testUser.setFirstName("Test");
                testUser.setLastName("User");
                testUser.setMobile("9876543210");
                testUser.setIsActive(true);

                Role role = new Role();
                role.setRoleId(1);
                role.setRoleName("ADMIN");
                testUser.setRoles(Set.of(role));

                testCredential = new UserCredential();
                testCredential.setUserId(1);
                testCredential.setUser(testUser);
                testCredential.setPasswordHash("$2a$10$encodedOldPassword");
                testCredential.setHashAlgo("BCRYPT");
                testCredential.setFailedLoginAttempts(0);
                testCredential.setAccountLocked(false);

                testUser.setCredential(testCredential);
        }

        private void setField(String name, Object value) throws Exception {
                Field field = PasswordService.class.getDeclaredField(name);
                field.setAccessible(true);
                field.set(passwordService, value);
        }

        // ─── Change Password ───────────────────────────────────────────────

        @Nested
        @DisplayName("changePassword")
        class ChangePasswordTests {

                @Test
                @DisplayName("succeeds with valid current password")
                void changePassword_success() {
                        when(userRepository.findByEmailWithRolesAndCredential("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));
                        when(passwordEncoder.matches("oldPass123", "$2a$10$encodedOldPassword"))
                                        .thenReturn(true);
                        when(passwordEncoder.matches("newPass456", "$2a$10$encodedOldPassword"))
                                        .thenReturn(false);
                        when(passwordEncoder.encode("newPass456"))
                                        .thenReturn("$2a$10$encodedNewPassword");

                        ChangePasswordRequest req = new ChangePasswordRequest(
                                        "oldPass123", "newPass456", "newPass456");

                        assertDoesNotThrow(() -> passwordService.changePassword(testUser, req));

                        verify(credentialRepository).save(java.util.Objects.requireNonNull(testCredential));
                        assertEquals("$2a$10$encodedNewPassword", testCredential.getPasswordHash());
                }

                @Test
                @DisplayName("fails when current password is incorrect")
                void changePassword_wrongCurrent() {
                        when(userRepository.findByEmailWithRolesAndCredential("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));
                        when(passwordEncoder.matches("wrongPass", "$2a$10$encodedOldPassword"))
                                        .thenReturn(false);

                        ChangePasswordRequest req = new ChangePasswordRequest(
                                        "wrongPass", "newPass456", "newPass456");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.changePassword(testUser, req));
                        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
                        assertTrue(ex.getMessage().contains("Current password is incorrect"));
                }

                @Test
                @DisplayName("fails when new password matches current")
                void changePassword_sameAsCurrent() {
                        when(userRepository.findByEmailWithRolesAndCredential("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));
                        when(passwordEncoder.matches("oldPass123", "$2a$10$encodedOldPassword"))
                                        .thenReturn(true);
                        when(passwordEncoder.matches("oldPass123", "$2a$10$encodedOldPassword"))
                                        .thenReturn(true); // new == old

                        ChangePasswordRequest req = new ChangePasswordRequest(
                                        "oldPass123", "oldPass123", "oldPass123");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.changePassword(testUser, req));
                        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
                }

                @Test
                @DisplayName("fails when confirm does not match new password")
                void changePassword_mismatch() {
                        when(userRepository.findByEmailWithRolesAndCredential("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));
                        when(passwordEncoder.matches("oldPass123", "$2a$10$encodedOldPassword"))
                                        .thenReturn(true);

                        ChangePasswordRequest req = new ChangePasswordRequest(
                                        "oldPass123", "newPass456", "differentPass");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.changePassword(testUser, req));
                        assertTrue(ex.getMessage().contains("do not match"));
                }
        }

        // ─── Forgot Password ──────────────────────────────────────────────

        @Nested
        @DisplayName("forgotPassword")
        class ForgotPasswordTests {

                @SuppressWarnings("null")
                @Test
                @DisplayName("succeeds for existing user, sends email and WhatsApp")
                void forgotPassword_success() {
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(null);
                        when(valueOperations.increment("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(1L);
                        when(userRepository.findByEmail("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));

                        ForgotPasswordRequest req = new ForgotPasswordRequest("user@baithak.com");
                        assertDoesNotThrow(() -> passwordService.forgotPassword(req));

                        verify(resetTokenRepository).invalidateAllTokensForUser(testUser);
                        verify(resetTokenRepository).save(any(PasswordResetToken.class));
                        verify(emailNotificationService).sendPasswordResetToken(
                                        eq("user@baithak.com"), anyString(), eq("Test"));
                        verify(whatsAppNotificationService).sendPasswordResetToken(
                                        eq("9876543210"), anyString(), eq("Test"));
                }

                @SuppressWarnings("null")
                @Test
                @DisplayName("silently returns for non-existent email (prevents enumeration)")
                void forgotPassword_nonExistentEmail() {
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:unknown@baithak.com"))
                                        .thenReturn(null);
                        when(valueOperations.increment("baithak:forgot-password:rate:unknown@baithak.com"))
                                        .thenReturn(1L);
                        when(userRepository.findByEmail("unknown@baithak.com"))
                                        .thenReturn(Optional.empty());

                        ForgotPasswordRequest req = new ForgotPasswordRequest("unknown@baithak.com");
                        assertDoesNotThrow(() -> passwordService.forgotPassword(req));

                        verify(resetTokenRepository, never()).save(any());
                        verify(emailNotificationService, never()).sendPasswordResetToken(any(), any(), any());
                }

                @Test
                @DisplayName("rate limit: throws 429 when exceeded (2 per day)")
                void forgotPassword_rateLimited() {
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn("2");

                        ForgotPasswordRequest req = new ForgotPasswordRequest("user@baithak.com");
                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.forgotPassword(req));

                        assertEquals(HttpStatus.TOO_MANY_REQUESTS, ex.getStatus());
                        assertTrue(ex.getMessage().contains("2 times per day"));

                        // Should NOT proceed to look up user or send notifications
                        verify(userRepository, never()).findByEmail(any());
                        verify(emailNotificationService, never()).sendPasswordResetToken(any(), any(), any());
                }

                @SuppressWarnings("null")
                @Test
                @DisplayName("rate limit: first request sets TTL on counter key")
                void forgotPassword_setsRateLimitTTL() {
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(null);
                        when(valueOperations.increment("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(1L);
                        when(userRepository.findByEmail("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));

                        passwordService.forgotPassword(new ForgotPasswordRequest("user@baithak.com"));

                        // Verify TTL was set on the rate limit key
                        verify(redisTemplate).expire(eq("baithak:forgot-password:rate:user@baithak.com"), any());
                }

                @SuppressWarnings("null")
                @Test
                @DisplayName("rate limit: allows exactly max requests")
                void forgotPassword_allowsUpToLimit() {
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn("1"); // 1 previous request, below limit of 2
                        when(valueOperations.increment("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(2L);
                        when(userRepository.findByEmail("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));

                        ForgotPasswordRequest req = new ForgotPasswordRequest("user@baithak.com");
                        assertDoesNotThrow(() -> passwordService.forgotPassword(req));

                        verify(resetTokenRepository).save(any(PasswordResetToken.class));
                }

                @Test
                @DisplayName("does not send WhatsApp when mobile is null")
                void forgotPassword_noMobile() {
                        testUser.setMobile(null);
                        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                        when(valueOperations.get("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(null);
                        when(valueOperations.increment("baithak:forgot-password:rate:user@baithak.com"))
                                        .thenReturn(1L);
                        when(userRepository.findByEmail("user@baithak.com"))
                                        .thenReturn(Optional.of(testUser));

                        passwordService.forgotPassword(new ForgotPasswordRequest("user@baithak.com"));

                        verify(whatsAppNotificationService, never()).sendPasswordResetToken(any(), any(), any());
                }
        }

        // ─── Reset Password ───────────────────────────────────────────────

        @Nested
        @DisplayName("resetPassword")
        class ResetPasswordTests {

                @Test
                @DisplayName("succeeds with valid token, updates password and unlocks account")
                void resetPassword_success_unlocksAccount() {
                        testCredential.setAccountLocked(true);
                        testCredential.setFailedLoginAttempts(5);

                        PasswordResetToken resetToken = new PasswordResetToken();
                        resetToken.setId(1);
                        resetToken.setToken("validtoken123");
                        resetToken.setUser(testUser);
                        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(10));
                        resetToken.setUsed(false);

                        when(resetTokenRepository.findByTokenAndUsedFalse("validtoken123"))
                                        .thenReturn(Optional.of(resetToken));
                        when(passwordEncoder.encode("newPass789"))
                                        .thenReturn("$2a$10$encodedResetPassword");

                        ResetPasswordRequest req = new ResetPasswordRequest(
                                        "validtoken123", "newPass789", "newPass789");

                        assertDoesNotThrow(() -> passwordService.resetPassword(req));

                        // Verify password updated
                        assertEquals("$2a$10$encodedResetPassword", testCredential.getPasswordHash());

                        // Verify account unlocked
                        assertFalse(testCredential.getAccountLocked());
                        assertEquals(0, testCredential.getFailedLoginAttempts());

                        // Verify token marked used
                        assertTrue(resetToken.getUsed());
                        verify(credentialRepository).save(java.util.Objects.requireNonNull(testCredential));
                        verify(resetTokenRepository).save(resetToken);
                }

                @Test
                @DisplayName("fails with invalid or used token")
                void resetPassword_invalidToken() {
                        when(resetTokenRepository.findByTokenAndUsedFalse("badtoken"))
                                        .thenReturn(Optional.empty());

                        ResetPasswordRequest req = new ResetPasswordRequest(
                                        "badtoken", "newPass789", "newPass789");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.resetPassword(req));
                        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
                        assertTrue(ex.getMessage().contains("Invalid or already used"));
                }

                @Test
                @DisplayName("fails with expired token")
                void resetPassword_expiredToken() {
                        PasswordResetToken resetToken = new PasswordResetToken();
                        resetToken.setToken("expiredtoken");
                        resetToken.setUser(testUser);
                        resetToken.setExpiresAt(LocalDateTime.now().minusMinutes(1)); // expired
                        resetToken.setUsed(false);

                        when(resetTokenRepository.findByTokenAndUsedFalse("expiredtoken"))
                                        .thenReturn(Optional.of(resetToken));

                        ResetPasswordRequest req = new ResetPasswordRequest(
                                        "expiredtoken", "newPass789", "newPass789");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.resetPassword(req));
                        assertTrue(ex.getMessage().contains("expired"));
                }

                @Test
                @DisplayName("fails when confirm does not match new password")
                void resetPassword_confirmMismatch() {
                        PasswordResetToken resetToken = new PasswordResetToken();
                        resetToken.setToken("validtoken");
                        resetToken.setUser(testUser);
                        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(10));
                        resetToken.setUsed(false);

                        when(resetTokenRepository.findByTokenAndUsedFalse("validtoken"))
                                        .thenReturn(Optional.of(resetToken));

                        ResetPasswordRequest req = new ResetPasswordRequest(
                                        "validtoken", "newPass789", "differentPass");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> passwordService.resetPassword(req));
                        assertTrue(ex.getMessage().contains("do not match"));
                }
        }
}
