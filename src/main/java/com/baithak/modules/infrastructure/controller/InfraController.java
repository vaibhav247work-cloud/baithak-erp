package com.baithak.modules.infrastructure.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.infrastructure.dto.*;
import com.baithak.modules.infrastructure.service.InfraService;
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

@RestController
@RequiredArgsConstructor
@Tag(name = "Infrastructure Management", description = "Categories, Items, and Room Assignment APIs")
public class InfraController {

    private final InfraService infraService;

    // ── Categories ──

    @PostMapping("/api/infra/categories")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a category")
    public ResponseEntity<ApiResponse<InfraCategoryResponse>> createCategory(
            @Valid @RequestBody InfraCategoryRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", infraService.createCategory(request, currentUser)));
    }

    @GetMapping("/api/infra/categories")
    @Operation(summary = "Get all categories")
    public ResponseEntity<ApiResponse<List<InfraCategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", infraService.getAllCategories()));
    }

    // ── Items ──

    @PostMapping("/api/infra/items")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create an item")
    public ResponseEntity<ApiResponse<InfraItemResponse>> createItem(
            @Valid @RequestBody InfraItemRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item created", infraService.createItem(request, currentUser)));
    }

    @GetMapping("/api/infra/items")
    @Operation(summary = "Get all items")
    public ResponseEntity<ApiResponse<List<InfraItemResponse>>> getAllItems() {
        return ResponseEntity.ok(ApiResponse.success("Items retrieved", infraService.getAllItems()));
    }

    // ── Room Infrastructure ──

    @PostMapping("/api/baithakrooms/{id}/infra")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Assign infrastructure to a room")
    public ResponseEntity<ApiResponse<RoomInfraResponse>> assignToRoom(
            @PathVariable int id,
            @Valid @RequestBody RoomInfraRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Infrastructure assigned",
                        infraService.assignToRoom(id, request, currentUser)));
    }

    @GetMapping("/api/baithakrooms/{id}/infra")
    @Operation(summary = "Get infrastructure for a room")
    public ResponseEntity<ApiResponse<List<RoomInfraResponse>>> getRoomInfra(@PathVariable int id) {
        return ResponseEntity
                .ok(ApiResponse.success("Infrastructure retrieved", infraService.getRoomInfrastructure(id)));
    }

    @PutMapping("/api/baithakrooms/{id}/infra/{infraId}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Update room infrastructure")
    public ResponseEntity<ApiResponse<RoomInfraResponse>> updateRoomInfra(
            @PathVariable int id, @PathVariable int infraId,
            @Valid @RequestBody RoomInfraRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Infrastructure updated",
                infraService.updateRoomInfra(id, infraId, request, currentUser)));
    }

    @DeleteMapping("/api/baithakrooms/{id}/infra/{infraId}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Remove infrastructure from a room")
    public ResponseEntity<ApiResponse<Void>> deleteRoomInfra(@PathVariable int id, @PathVariable int infraId) {
        infraService.deleteRoomInfra(id, infraId);
        return ResponseEntity.ok(ApiResponse.success("Infrastructure removed", null));
    }
}
