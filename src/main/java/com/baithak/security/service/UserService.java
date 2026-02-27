package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.security.dto.UpdateUserRequest;
import com.baithak.security.dto.UserResponse;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.repository.RoleRepository;
import com.baithak.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.baithak.security.service.AuthenticationService.toUserResponse;

/**
 * UserService — CRUD operations for users.
 * Only ADMIN and SUPER_ADMIN can access these endpoints.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    /**
     * Get all users.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(AuthenticationService::toUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(@NonNull Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));
        return toUserResponse(user);
    }

    /**
     * Update an existing user. Optionally update roles.
     */
    @Transactional
    public UserResponse updateUser(@NonNull Integer userId, UpdateUserRequest request, User currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // Check email uniqueness if changed
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                        "Email already exists: " + request.email());
            }
            user.setEmail(request.email());
        }

        // Update fields (only non-null values)
        if (request.firstName() != null)
            user.setFirstName(request.firstName());
        if (request.lastName() != null)
            user.setLastName(request.lastName());
        if (request.mobile() != null)
            user.setMobile(request.mobile());
        if (request.altMobile() != null)
            user.setAltMobile(request.altMobile());
        if (request.address() != null)
            user.setAddress(request.address());
        if (request.area() != null)
            user.setArea(request.area());
        if (request.city() != null)
            user.setCity(request.city());
        if (request.state() != null)
            user.setState(request.state());
        if (request.pincode() != null)
            user.setPincode(request.pincode());
        if (request.education() != null)
            user.setEducation(request.education());
        if (request.businessInfo() != null)
            user.setBusinessInfo(request.businessInfo());

        // Update roles if provided
        if (request.roleNames() != null && !request.roleNames().isEmpty()) {
            // ADMIN cannot modify roles of a SUPER_ADMIN user
            if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                        "Only SUPER_ADMIN can modify roles of a SUPER_ADMIN user");
            }
            // ADMIN cannot assign SUPER_ADMIN role
            if (request.roleNames().contains(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                        "Only SUPER_ADMIN can assign SUPER_ADMIN role");
            }
            Set<Role> roles = roleRepository.findByRoleNameIn(request.roleNames());
            if (roles.size() != request.roleNames().size()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "One or more invalid role names");
            }
            user.setRoles(roles);
        }

        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("User updated: {} by {}", user.getEmail(), currentUser.getEmail());
        return toUserResponse(user);
    }

    // ─── Role Assignment ──────────────────────────────────────────────

    /**
     * Assign roles to a user (additive — merges with existing roles).
     *
     * Business rules:
     * - Only ADMIN and SUPER_ADMIN can assign roles (enforced at controller
     * via @RoleRequired)
     * - ADMIN cannot assign SUPER_ADMIN role
     * - ADMIN cannot modify a SUPER_ADMIN user's roles
     * - Cannot modify your own roles (prevents privilege escalation)
     */
    @Transactional
    public UserResponse assignRoles(@NonNull Integer userId, Set<String> roleNames, User currentUser) {
        validateRoleModification(userId, roleNames, currentUser);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ADMIN cannot modify SUPER_ADMIN user's roles
        if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can modify roles of a SUPER_ADMIN user");
        }

        // ADMIN cannot assign SUPER_ADMIN role
        if (roleNames.contains(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can assign SUPER_ADMIN role");
        }

        // Validate all role names exist
        Set<Role> rolesToAdd = roleRepository.findByRoleNameIn(roleNames);
        if (rolesToAdd.size() != roleNames.size()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "One or more invalid role names");
        }

        // Merge with existing roles
        user.getRoles().addAll(rolesToAdd);
        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("Roles assigned to user {}: {} by {}", user.getEmail(), roleNames, currentUser.getEmail());
        return toUserResponse(user);
    }

    /**
     * Revoke roles from a user (subtractive — removes specified roles).
     *
     * Business rules:
     * - Only ADMIN and SUPER_ADMIN can revoke roles (enforced at controller
     * via @RoleRequired)
     * - ADMIN cannot revoke SUPER_ADMIN role
     * - ADMIN cannot modify a SUPER_ADMIN user's roles
     * - Cannot modify your own roles (prevents self-lockout)
     * - At least one role must remain after revocation
     */
    @Transactional
    public UserResponse revokeRoles(@NonNull Integer userId, Set<String> roleNames, User currentUser) {
        validateRoleModification(userId, roleNames, currentUser);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ADMIN cannot modify SUPER_ADMIN user's roles
        if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can modify roles of a SUPER_ADMIN user");
        }

        // ADMIN cannot revoke SUPER_ADMIN role
        if (roleNames.contains(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can revoke SUPER_ADMIN role");
        }

        // Check that user actually has these roles
        Set<String> currentRoleNames = user.getRoleNames();
        Set<String> invalidRevocations = roleNames.stream()
                .filter(r -> !currentRoleNames.contains(r))
                .collect(Collectors.toSet());
        if (!invalidRevocations.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "User does not have roles: " + invalidRevocations);
        }

        // Ensure at least one role remains after revocation
        long remainingRoles = currentRoleNames.stream()
                .filter(r -> !roleNames.contains(r))
                .count();
        if (remainingRoles == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Cannot revoke all roles. User must retain at least one role");
        }

        // Remove the specified roles
        user.getRoles().removeIf(role -> roleNames.contains(role.getRoleName()));
        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("Roles revoked from user {}: {} by {}", user.getEmail(), roleNames, currentUser.getEmail());
        return toUserResponse(user);
    }

    /**
     * Common validation for role modification operations.
     */
    private void validateRoleModification(Integer userId, Set<String> roleNames, User currentUser) {
        // Cannot modify your own roles
        if (userId.equals(currentUser.getUserId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Cannot modify your own roles");
        }

        if (roleNames == null || roleNames.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "At least one role name is required");
        }
    }

    // ─── Custom Permission Management
    // ──────────────────────────────────────────────

    /**
     * Assign custom permissions to a user (additive).
     */
    @Transactional
    public UserResponse assignPermissions(@NonNull Integer userId, Set<String> permissions, User currentUser) {
        if (permissions == null || permissions.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "At least one permission is required");
        }

        if (userId.equals(currentUser.getUserId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "Cannot modify your own permissions");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ADMIN cannot modify SUPER_ADMIN user's permissions
        if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can modify permissions of a SUPER_ADMIN user");
        }

        user.getCustomPermissions().addAll(permissions);
        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("Permissions assigned to user {}: {} by {}", user.getEmail(), permissions, currentUser.getEmail());
        return toUserResponse(user);
    }

    /**
     * Revoke custom permissions from a user.
     */
    @Transactional
    public UserResponse revokePermissions(@NonNull Integer userId, Set<String> permissions, User currentUser) {
        if (permissions == null || permissions.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "At least one permission is required");
        }

        if (userId.equals(currentUser.getUserId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "Cannot modify your own permissions");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ADMIN cannot modify SUPER_ADMIN user's permissions
        if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "Only SUPER_ADMIN can modify permissions of a SUPER_ADMIN user");
        }

        user.getCustomPermissions().removeAll(permissions);
        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("Permissions revoked from user {}: {} by {}", user.getEmail(), permissions, currentUser.getEmail());
        return toUserResponse(user);
    }

    /**
     * Deactivate a user. Cannot deactivate yourself.
     */
    @Transactional
    public UserResponse deactivateUser(@NonNull Integer userId, User currentUser) {
        if (userId.equals(currentUser.getUserId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "Cannot deactivate your own account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ADMIN cannot deactivate SUPER_ADMIN
        if (user.hasRole(Role.SUPER_ADMIN) && !currentUser.hasRole(Role.SUPER_ADMIN)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden", "Cannot deactivate SUPER_ADMIN user");
        }

        user.setIsActive(false);
        user.setUpdatedBy(currentUser.getUserId());
        user = userRepository.save(user);

        log.info("User deactivated: {} by {}", user.getEmail(), currentUser.getEmail());
        return toUserResponse(user);
    }
}
