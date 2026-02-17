package com.baithak.modules.baithak.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.baithak.dto.ApprovalRequest;
import com.baithak.modules.baithak.dto.BaithakRequest;
import com.baithak.modules.baithak.dto.BaithakResponse;
import com.baithak.modules.baithak.service.BaithakService;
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
 * Baithak Controller — CRUD + approval workflow endpoints.
 */
@RestController
@RequestMapping("/api/baithak")
@RequiredArgsConstructor
@Tag(name = "Baithak Management", description = "Baithak registration and approval APIs")
public class BaithakController {

    private final BaithakService baithakService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new baithak", description = "Always created with Pending status")
    public ResponseEntity<ApiResponse<BaithakResponse>> create(
            @Valid @RequestBody BaithakRequest request,
            @AuthenticationPrincipal User currentUser) {
        BaithakResponse response = baithakService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Baithak created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all baithaks")
    public ResponseEntity<ApiResponse<List<BaithakResponse>>> getAll() {
        List<BaithakResponse> baithaks = baithakService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Baithaks retrieved", baithaks));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get baithak by ID")
    public ResponseEntity<ApiResponse<BaithakResponse>> getById(@PathVariable int id) {
        BaithakResponse baithak = baithakService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Baithak retrieved", baithak));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update a baithak")
    public ResponseEntity<ApiResponse<BaithakResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody BaithakRequest request,
            @AuthenticationPrincipal User currentUser) {
        BaithakResponse response = baithakService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Baithak updated successfully", response));
    }

    @PatchMapping("/{id}/approve")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Change baithak approval status", description = "Valid transitions: Pending→Approved, Pending→Rejected, Approved→Deactive, Rejected→Pending")
    public ResponseEntity<ApiResponse<BaithakResponse>> approve(
            @PathVariable int id,
            @Valid @RequestBody ApprovalRequest request,
            @AuthenticationPrincipal User currentUser) {
        BaithakResponse response = baithakService.approve(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Baithak status updated", response));
    }

    @GetMapping("/{id}/children")
    @Operation(summary = "List sub-baithaks (children) of a parent baithak")
    public ResponseEntity<ApiResponse<List<BaithakResponse>>> getChildren(@PathVariable int id) {
        List<BaithakResponse> children = baithakService.getChildren(id);
        return ResponseEntity.ok(ApiResponse.success("Sub-baithaks retrieved", children));
    }
}
