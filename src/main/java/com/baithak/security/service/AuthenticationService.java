package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.security.dto.*;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.entity.UserCredential;
import com.baithak.security.repository.RoleRepository;
import com.baithak.security.repository.UserCredentialRepository;
import com.baithak.security.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * AuthenticationService — handles login (with account locking) and user
 * registration.
 *
 * LOGIN FLOW:
 * 1. Find user by email (with roles + credential eager loaded)
 * 2. Check account_locked → 423 if locked
 * 3. Verify BCrypt password
 * 4. On failure: increment failed_login_attempts, lock if >= threshold
 * 5. On success: reset attempts, update last_login_at/ip, generate JWT
 *
 * REGISTER FLOW (single transaction):
 * 1. Validate email uniqueness
 * 2. Validate caller cannot create SUPER_ADMIN (unless caller is SUPER_ADMIN)
 * 3. INSERT users
 * 4. INSERT user_credentials (BCrypt hash)
 * 5. INSERT user_roles (link to each role)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final UserCredentialRepository credentialRepository;
        private final JwtService jwtService;
        private final PasswordEncoder passwordEncoder;

        @Value("${app.security.jwt.expiration}")
        private long jwtExpiration;

        @Value("${app.security.account-lock-threshold:5}")
        private int accountLockThreshold;

        /**
         * Login with email + password. Handles account locking.
         */
        @Transactional
        public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
                log.debug("Login attempt for email: {}", request.email());

                // Step 1: Find user with roles + credential
                User user = userRepository.findByEmailWithRolesAndCredential(request.email())
                                .orElseThrow(() -> new BusinessException(
                                                HttpStatus.UNAUTHORIZED, "Unauthorized", "Invalid email or password"));

                UserCredential credential = user.getCredential();
                if (credential == null) {
                        throw new BusinessException(HttpStatus.UNAUTHORIZED, "Unauthorized", "No credentials found");
                }

                // Step 2: Check if account is locked
                if (credential.getAccountLocked()) {
                        throw new BusinessException(HttpStatus.LOCKED, "Account Locked",
                                        "Account is locked due to too many failed login attempts. Contact admin.");
                }

                // Step 3: Verify password
                if (!passwordEncoder.matches(request.password(), credential.getPasswordHash())) {
                        // Step 4: Increment failed attempts
                        int attempts = credential.getFailedLoginAttempts() + 1;
                        credential.setFailedLoginAttempts(attempts);

                        if (attempts >= accountLockThreshold) {
                                credential.setAccountLocked(true);
                                credentialRepository.save(credential);
                                log.warn("Account locked for user: {} after {} failed attempts", request.email(),
                                                attempts);
                                throw new BusinessException(HttpStatus.LOCKED, "Account Locked",
                                                "Account locked after " + attempts + " failed attempts.");
                        }

                        credentialRepository.save(credential);
                        throw new BusinessException(HttpStatus.UNAUTHORIZED, "Unauthorized",
                                        "Invalid email or password");
                }

                // Step 5: Success — reset attempts, update login info
                credential.setFailedLoginAttempts(0);
                credential.setLastLoginAt(LocalDateTime.now());
                credential.setLastLoginIp(httpRequest.getRemoteAddr());
                credentialRepository.save(credential);

                // Step 6: Generate JWT with roles
                String accessToken = jwtService.generateToken(user);
                String refreshToken = jwtService.generateRefreshToken(user);

                log.info("User '{}' logged in successfully", request.email());

                return new LoginResponse(
                                accessToken, refreshToken, "Bearer", jwtExpiration / 1000,
                                new LoginResponse.UserInfo(
                                                user.getUserId(), user.getEmail(),
                                                user.getFirstName(), user.getLastName(),
                                                user.getRoleNames()));
        }

        /**
         * Refresh an access token using a valid refresh token.
         */
        public LoginResponse refreshToken(String refreshToken) {
                String email = jwtService.extractUsername(refreshToken);
                User user = userRepository.findByEmailWithRolesAndCredential(email)
                                .orElseThrow(() -> new BusinessException(
                                                HttpStatus.UNAUTHORIZED, "Unauthorized", "User not found"));

                if (!jwtService.isTokenValid(refreshToken, user)) {
                        throw new BusinessException(HttpStatus.UNAUTHORIZED, "Unauthorized", "Invalid refresh token");
                }

                String newAccessToken = jwtService.generateToken(user);

                return new LoginResponse(
                                newAccessToken, refreshToken, "Bearer", jwtExpiration / 1000,
                                new LoginResponse.UserInfo(
                                                user.getUserId(), user.getEmail(),
                                                user.getFirstName(), user.getLastName(),
                                                user.getRoleNames()));
        }

        /**
         * Register a new user (single transaction).
         * Caller must be SUPER_ADMIN or ADMIN. Only SUPER_ADMIN can create SUPER_ADMIN
         * users.
         */
        @Transactional
        public UserResponse register(CreateUserRequest request, User currentUser) {
                log.debug("Registering new user with email: {}", request.email());

                // Validate email uniqueness
                if (userRepository.existsByEmail(request.email())) {
                        throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                                        "Email already exists: " + request.email());
                }

                // Validate SUPER_ADMIN creation restriction
                if (request.roleNames().contains(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
                        throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                                        "Only SUPER_ADMIN can create SUPER_ADMIN users");
                }

                // Resolve roles from DB
                Set<Role> roles = roleRepository.findByRoleNameIn(request.roleNames());
                if (roles.size() != request.roleNames().size()) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                                        "One or more invalid role names");
                }

                // Create user
                User user = new User();
                user.setFirstName(request.firstName());
                user.setLastName(request.lastName());
                user.setEmail(request.email());
                user.setMobile(request.mobile());
                user.setAltMobile(request.altMobile());
                user.setAddress(request.address());
                user.setArea(request.area());
                user.setCity(request.city());
                user.setState(request.state());
                user.setPincode(request.pincode());
                user.setEducation(request.education());
                user.setBusinessInfo(request.businessInfo());
                user.setIsActive(true);
                user.setCreatedBy(currentUser.getUserId());
                user.setRoles(roles);

                // Create credential (BCrypt hash)
                UserCredential credential = new UserCredential();
                credential.setUser(user);
                credential.setPasswordHash(passwordEncoder.encode(request.password()));
                credential.setHashAlgo("BCRYPT");
                credential.setFailedLoginAttempts(0);
                credential.setAccountLocked(false);
                user.setCredential(credential);

                user = userRepository.save(user);

                log.info("User registered: {} with roles: {}", user.getEmail(), user.getRoleNames());

                return toUserResponse(user);
        }

        public static UserResponse toUserResponse(User user) {
                return new UserResponse(
                                user.getUserId(), user.getFirstName(), user.getLastName(),
                                user.getEmail(), user.getMobile(), user.getAltMobile(),
                                user.getAddress(), user.getArea(), user.getCity(),
                                user.getState(), user.getPincode(), user.getEducation(),
                                user.getBusinessInfo(), user.getIsActive(), user.getRoleNames(),
                                user.getCreatedAt(), user.getUpdatedAt());
        }
}
