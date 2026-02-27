package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.security.dto.LoginRequest;
import com.baithak.security.dto.LoginResponse;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.entity.UserCredential;
import com.baithak.security.repository.RoleRepository;
import com.baithak.security.repository.UserCredentialRepository;
import com.baithak.security.repository.UserRepository;
import com.baithak.tenant.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthenticationService — login, refresh, logout flows.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

        @Mock
        private UserRepository userRepository;
        @Mock
        private RoleRepository roleRepository;
        @Mock
        private UserCredentialRepository credentialRepository;
        @Mock
        private JwtService jwtService;
        @Mock
        private PasswordEncoder passwordEncoder;
        @Mock
        private RedisSessionService redisSessionService;
        @Mock
        private TenantTokenConfigService tenantTokenConfigService;
        @Mock
        private HttpServletRequest httpServletRequest;

        @InjectMocks
        private AuthenticationService authenticationService;

        private User testUser;
        private UserCredential testCredential;

        @BeforeEach
        void setUp() throws Exception {
                // Set @Value fields via reflection
                Field lockThreshold = AuthenticationService.class.getDeclaredField("accountLockThreshold");
                lockThreshold.setAccessible(true);
                lockThreshold.set(authenticationService, 5);

                // Set tenant context
                TenantContext.setTenantId("test-tenant");

                // Create test user
                testUser = new User();
                testUser.setUserId(1);
                testUser.setEmail("admin@baithak.com");
                testUser.setFirstName("Admin");
                testUser.setLastName("User");
                testUser.setIsActive(true);

                Role role = new Role();
                role.setRoleId(1);
                role.setRoleName("ADMIN");
                testUser.setRoles(Set.of(role));

                testCredential = new UserCredential();
                testCredential.setUserId(1);
                testCredential.setUser(testUser);
                testCredential.setPasswordHash("$2a$10$encoded");
                testCredential.setHashAlgo("BCRYPT");
                testCredential.setFailedLoginAttempts(0);
                testCredential.setAccountLocked(false);
                testUser.setCredential(testCredential);
        }

        @AfterEach
        void tearDown() {
                TenantContext.clear();
        }

        // ─── Login ─────────────────────────────────────────────────────────

        @Nested
        @DisplayName("login")
        class LoginTests {

                @Test
                @DisplayName("succeeds with valid credentials")
                void login_success() {
                        when(userRepository.findByEmailWithRolesAndCredential("admin@baithak.com"))
                                        .thenReturn(Optional.of(java.util.Objects.requireNonNull(testUser)));
                        when(passwordEncoder.matches("password123", "$2a$10$encoded"))
                                        .thenReturn(true);
                        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");
                        when(tenantTokenConfigService.getAccessTokenExpiryMinutes("test-tenant"))
                                        .thenReturn(1440L);
                        when(redisSessionService.createSession("test-tenant", 1, "127.0.0.1"))
                                        .thenReturn(new RedisSessionService.SessionCreateResult(
                                                        "session-1", "opaque-refresh-token", 10080L));
                        when(jwtService.generateToken(java.util.Objects.requireNonNull(testUser), 1440L))
                                        .thenReturn("jwt-access-token");

                        LoginRequest req = new LoginRequest("admin@baithak.com", "password123");
                        LoginResponse response = authenticationService.login(req, httpServletRequest);

                        assertNotNull(response);
                        assertEquals("jwt-access-token", response.accessToken());
                        assertEquals("opaque-refresh-token", response.refreshToken());
                        assertEquals("Bearer", response.tokenType());
                        assertEquals(1440L * 60, response.expiresIn());
                        assertEquals("admin@baithak.com", response.userInfo().email());

                        // Verify attempts reset
                        assertEquals(0, java.util.Objects.requireNonNull(testCredential).getFailedLoginAttempts());
                        verify(credentialRepository).save(java.util.Objects.requireNonNull(testCredential));
                }

                @Test
                @DisplayName("fails with wrong password and increments attempts")
                void login_wrongPassword() {
                        when(userRepository.findByEmailWithRolesAndCredential("admin@baithak.com"))
                                        .thenReturn(Optional.of(java.util.Objects.requireNonNull(testUser)));
                        when(passwordEncoder.matches("wrong", "$2a$10$encoded"))
                                        .thenReturn(false);

                        LoginRequest req = new LoginRequest("admin@baithak.com", "wrong");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> authenticationService.login(req, httpServletRequest));
                        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());

                        // Verify attempts incremented
                        assertEquals(1, java.util.Objects.requireNonNull(testCredential).getFailedLoginAttempts());
                        verify(credentialRepository).save(java.util.Objects.requireNonNull(testCredential));
                }

                @Test
                @DisplayName("locks account after threshold reached")
                void login_locksAccount() {
                        java.util.Objects.requireNonNull(testCredential).setFailedLoginAttempts(4); // one more will
                                                                                                    // lock
                                                                                                    // (threshold=5)
                        when(userRepository.findByEmailWithRolesAndCredential("admin@baithak.com"))
                                        .thenReturn(Optional.of(java.util.Objects.requireNonNull(testUser)));
                        when(passwordEncoder.matches("wrong", "$2a$10$encoded"))
                                        .thenReturn(false);

                        LoginRequest req = new LoginRequest("admin@baithak.com", "wrong");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> authenticationService.login(req, httpServletRequest));
                        assertEquals(HttpStatus.LOCKED, ex.getStatus());

                        assertTrue(java.util.Objects.requireNonNull(testCredential).getAccountLocked());
                        assertEquals(5, testCredential.getFailedLoginAttempts());
                }

                @Test
                @DisplayName("rejects login for locked account")
                void login_accountLocked() {
                        java.util.Objects.requireNonNull(testCredential).setAccountLocked(true);
                        when(userRepository.findByEmailWithRolesAndCredential("admin@baithak.com"))
                                        .thenReturn(Optional.of(java.util.Objects.requireNonNull(testUser)));

                        LoginRequest req = new LoginRequest("admin@baithak.com", "password123");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> authenticationService.login(req, httpServletRequest));
                        assertEquals(HttpStatus.LOCKED, ex.getStatus());
                }

                @Test
                @DisplayName("fails for non-existent email")
                void login_userNotFound() {
                        when(userRepository.findByEmailWithRolesAndCredential("nobody@baithak.com"))
                                        .thenReturn(Optional.empty());

                        LoginRequest req = new LoginRequest("nobody@baithak.com", "password");

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> authenticationService.login(req, httpServletRequest));
                        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
                }
        }

        // ─── Refresh ───────────────────────────────────────────────────────

        @Nested
        @DisplayName("refreshToken")
        class RefreshTests {

                @Test
                @DisplayName("succeeds with valid refresh token")
                void refresh_success() {
                        when(redisSessionService.refreshSession("valid-refresh", "test-tenant"))
                                        .thenReturn(new RedisSessionService.SessionRefreshResult(
                                                        1, "session-1", "new-refresh-token", 10080L));
                        when(userRepository.findById(1))
                                        .thenReturn(Optional.of(java.util.Objects.requireNonNull(testUser)));
                        when(tenantTokenConfigService.getAccessTokenExpiryMinutes("test-tenant"))
                                        .thenReturn(1440L);
                        when(jwtService.generateToken(java.util.Objects.requireNonNull(testUser), 1440L))
                                        .thenReturn("new-jwt-token");

                        LoginResponse response = authenticationService.refreshToken("valid-refresh");

                        assertEquals("new-jwt-token", response.accessToken());
                        assertEquals("new-refresh-token", response.refreshToken());
                }

                @Test
                @DisplayName("fails with invalid refresh token")
                void refresh_invalidToken() {
                        when(redisSessionService.refreshSession("bad-token", "test-tenant"))
                                        .thenReturn(null);

                        BusinessException ex = assertThrows(BusinessException.class,
                                        () -> authenticationService.refreshToken("bad-token"));
                        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
                }
        }

        // ─── Logout ────────────────────────────────────────────────────────

        @Nested
        @DisplayName("logout")
        class LogoutTests {

                @Test
                @DisplayName("calls RedisSessionService.logout")
                void logout_callsRedis() {
                        when(redisSessionService.logout("token-123", "test-tenant"))
                                        .thenReturn(true);

                        assertDoesNotThrow(() -> authenticationService.logout("token-123"));

                        verify(redisSessionService).logout("token-123", "test-tenant");
                }

                @Test
                @DisplayName("does not throw when session not found")
                void logout_sessionNotFound() {
                        when(redisSessionService.logout("expired-token", "test-tenant"))
                                        .thenReturn(false);

                        assertDoesNotThrow(() -> authenticationService.logout("expired-token"));
                }
        }
}
