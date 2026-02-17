package com.baithak.modules.sadsya.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.sadsya.dto.*;
import com.baithak.modules.sadsya.service.SadsyaService;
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
 * Sadsya Controller — CRUD + transfer endpoints for student management.
 */
@RestController
@RequestMapping("/api/sadsya")
@RequiredArgsConstructor
@Tag(name = "Sadsya Management", description = "Sadsya (Student) CRUD & Transfer APIs")
public class SadsyaController {

    private final SadsyaService sadsyaService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new sadsya", description = "Creates user + credentials + sadsya record assigned to an approved Baithak")
    public ResponseEntity<ApiResponse<SadsyaResponse>> create(
            @Valid @RequestBody SadsyaRequest request,
            @AuthenticationPrincipal User currentUser) {
        SadsyaResponse response = sadsyaService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sadsya created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all sadsya")
    public ResponseEntity<ApiResponse<List<SadsyaResponse>>> getAll() {
        List<SadsyaResponse> list = sadsyaService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Sadsya retrieved", list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sadsya by ID")
    public ResponseEntity<ApiResponse<SadsyaResponse>> getById(@PathVariable int id) {
        SadsyaResponse response = sadsyaService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Sadsya retrieved", response));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update sadsya details")
    public ResponseEntity<ApiResponse<SadsyaResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody SadsyaUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        SadsyaResponse response = sadsyaService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Sadsya updated successfully", response));
    }

    @PostMapping("/{id}/transfer")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Transfer sadsya to another Baithak", description = "Uses pessimistic locking. Inserts transfer history, updates baithak_id.")
    public ResponseEntity<ApiResponse<SadsyaResponse>> transfer(
            @PathVariable int id,
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal User currentUser) {
        SadsyaResponse response = sadsyaService.transfer(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Sadsya transferred successfully", response));
    }

    @GetMapping("/{id}/transfers")
    @Operation(summary = "Get transfer history for a sadsya")
    public ResponseEntity<ApiResponse<List<TransferResponse>>> getTransferHistory(@PathVariable int id) {
        List<TransferResponse> history = sadsyaService.getTransferHistory(id);
        return ResponseEntity.ok(ApiResponse.success("Transfer history retrieved", history));
    }
}
