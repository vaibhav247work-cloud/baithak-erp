package com.baithak.security.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.security.annotation.RoleRequired;
import com.baithak.security.dto.UpdateUserRequest;
import com.baithak.security.dto.UserResponse;
import com.baithak.security.entity.User;
import com.baithak.security.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Management Controller — CRUD endpoints.
 * All endpoints require ADMIN or SUPER_ADMIN role.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User CRUD APIs")
public class UserController {

    private final UserService userService;

    @GetMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @GetMapping("/{userId}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable int userId) {
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("User retrieved", user));
    }

    @PutMapping("/{userId}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update user", description = "Update user details and optionally reassign roles")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable int userId,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal User currentUser) {
        UserResponse user = userService.updateUser(userId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", user));
    }

    @PatchMapping("/{userId}/deactivate")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Deactivate user", description = "Soft delete — sets is_active=false")
    public ResponseEntity<ApiResponse<UserResponse>> deactivateUser(
            @PathVariable int userId,
            @AuthenticationPrincipal User currentUser) {
        UserResponse user = userService.deactivateUser(userId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("User deactivated", user));
    }
}
