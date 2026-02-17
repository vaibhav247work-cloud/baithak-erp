package com.baithak.modules.staff.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.staff.dto.StaffRequest;
import com.baithak.modules.staff.dto.StaffResponse;
import com.baithak.modules.staff.dto.StaffUpdateRequest;
import com.baithak.modules.staff.service.StaffService;
import com.baithak.security.annotation.RoleRequired;
import com.baithak.security.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Staff Controller — CRUD endpoints for staff management.
 */
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management", description = "Staff CRUD APIs")
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new staff member", description = "Creates user + credentials + staff record in one step")
    public ResponseEntity<ApiResponse<StaffResponse>> create(
            @Valid @RequestBody StaffRequest request,
            @AuthenticationPrincipal User currentUser) {
        StaffResponse response = staffService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Staff created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all staff")
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getAll() {
        List<StaffResponse> staff = staffService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Staff retrieved", staff));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get staff by ID")
    public ResponseEntity<ApiResponse<StaffResponse>> getById(@PathVariable int id) {
        StaffResponse staff = staffService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Staff retrieved", staff));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update staff details")
    public ResponseEntity<ApiResponse<StaffResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody StaffUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        StaffResponse response = staffService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Staff updated successfully", response));
    }

    @PatchMapping("/{id}/deactivate")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Deactivate a staff member")
    public ResponseEntity<ApiResponse<StaffResponse>> deactivate(
            @PathVariable int id,
            @AuthenticationPrincipal User currentUser) {
        StaffResponse response = staffService.deactivate(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Staff deactivated", response));
    }
}
