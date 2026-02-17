package com.baithak.modules.baithakroom.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.baithakroom.dto.BaithakroomRequest;
import com.baithak.modules.baithakroom.dto.BaithakroomResponse;
import com.baithak.modules.baithakroom.service.BaithakroomService;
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
 * Baithakroom Controller — CRUD endpoints for physical locations.
 */
@RestController
@RequestMapping("/api/baithakrooms")
@RequiredArgsConstructor
@Tag(name = "Baithakroom Management", description = "Baithakroom (physical location) CRUD APIs")
public class BaithakroomController {

    private final BaithakroomService baithakroomService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new baithakroom")
    public ResponseEntity<ApiResponse<BaithakroomResponse>> create(
            @Valid @RequestBody BaithakroomRequest request,
            @AuthenticationPrincipal User currentUser) {
        BaithakroomResponse response = baithakroomService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Baithakroom created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all baithakrooms")
    public ResponseEntity<ApiResponse<List<BaithakroomResponse>>> getAll() {
        List<BaithakroomResponse> rooms = baithakroomService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Baithakrooms retrieved", rooms));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get baithakroom by ID")
    public ResponseEntity<ApiResponse<BaithakroomResponse>> getById(@PathVariable int id) {
        BaithakroomResponse room = baithakroomService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Baithakroom retrieved", room));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update a baithakroom")
    public ResponseEntity<ApiResponse<BaithakroomResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody BaithakroomRequest request,
            @AuthenticationPrincipal User currentUser) {
        BaithakroomResponse response = baithakroomService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Baithakroom updated successfully", response));
    }

    @PatchMapping("/{id}/deactivate")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Deactivate a baithakroom", description = "Soft delete — sets is_active=false")
    public ResponseEntity<ApiResponse<BaithakroomResponse>> deactivate(
            @PathVariable int id,
            @AuthenticationPrincipal User currentUser) {
        BaithakroomResponse response = baithakroomService.deactivate(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Baithakroom deactivated", response));
    }

    @DeleteMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN" })
    @Operation(summary = "Delete a baithakroom", description = "Hard delete — fails if linked to a Baithak")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable int id) {
        baithakroomService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Baithakroom deleted successfully"));
    }
}
