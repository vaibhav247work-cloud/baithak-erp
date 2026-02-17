package com.baithak.modules.nirupankarte.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.nirupankarte.dto.NirupankarteRequest;
import com.baithak.modules.nirupankarte.dto.NirupankarteResponse;
import com.baithak.modules.nirupankarte.dto.NirupankarteUpdateRequest;
import com.baithak.modules.nirupankarte.service.NirupankarteService;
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
 * Nirupankarte Controller — CRUD endpoints for teacher management.
 */
@RestController
@RequestMapping("/api/nirupankarte")
@RequiredArgsConstructor
@Tag(name = "Nirupankarte Management", description = "Nirupankarte (Teacher) CRUD APIs")
public class NirupankarteController {

    private final NirupankarteService nirupankarteService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new nirupankarte", description = "Creates user + credentials + nirupankarte record")
    public ResponseEntity<ApiResponse<NirupankarteResponse>> create(
            @Valid @RequestBody NirupankarteRequest request,
            @AuthenticationPrincipal User currentUser) {
        NirupankarteResponse response = nirupankarteService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nirupankarte created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all nirupankarte")
    public ResponseEntity<ApiResponse<List<NirupankarteResponse>>> getAll() {
        List<NirupankarteResponse> list = nirupankarteService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Nirupankarte retrieved", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get nirupankarte by ID")
    public ResponseEntity<ApiResponse<NirupankarteResponse>> getById(@PathVariable int id) {
        NirupankarteResponse response = nirupankarteService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Nirupankarte retrieved", response));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update nirupankarte details")
    public ResponseEntity<ApiResponse<NirupankarteResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody NirupankarteUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        NirupankarteResponse response = nirupankarteService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Nirupankarte updated successfully", response));
    }
}
