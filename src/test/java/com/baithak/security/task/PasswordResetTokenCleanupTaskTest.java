package com.baithak.security.task;

import com.baithak.security.repository.PasswordResetTokenRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PasswordResetTokenCleanupTask.
 */
@ExtendWith(MockitoExtension.class)
class PasswordResetTokenCleanupTaskTest {

    @Mock
    private PasswordResetTokenRepository resetTokenRepository;

    @InjectMocks
    private PasswordResetTokenCleanupTask cleanupTask;

    @Test
    @DisplayName("cleanupExpiredTokens: calls deleteExpiredTokens with current time")
    void cleanupExpiredTokens_callsRepository() {
        LocalDateTime before = LocalDateTime.now();

        cleanupTask.cleanupExpiredTokens();

        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(resetTokenRepository).deleteExpiredTokens(captor.capture());

        LocalDateTime capturedTime = captor.getValue();
        LocalDateTime after = LocalDateTime.now();

        // The captured time should be between before and after
        assertFalse(capturedTime.isBefore(before));
        assertFalse(capturedTime.isAfter(after));
    }

    @Test
    @DisplayName("cleanupExpiredTokens: does not throw when repository fails")
    void cleanupExpiredTokens_handlesException() {
        doThrow(new RuntimeException("DB error"))
                .when(resetTokenRepository).deleteExpiredTokens(any());

        assertDoesNotThrow(() -> cleanupTask.cleanupExpiredTokens());
    }
}
