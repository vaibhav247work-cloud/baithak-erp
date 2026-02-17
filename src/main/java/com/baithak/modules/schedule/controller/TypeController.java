package com.baithak.modules.schedule.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.schedule.dto.TypeRequest;
import com.baithak.modules.schedule.dto.TypeResponse;
import com.baithak.modules.schedule.service.TypeService;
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
@RequestMapping("/api/types")
@RequiredArgsConstructor
@Tag(name = "Type Management", description = "Session Type (Male/Female) APIs")
public class TypeController {

    private final TypeService typeService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new type")
    public ResponseEntity<ApiResponse<TypeResponse>> create(
            @Valid @RequestBody TypeRequest request,
            @AuthenticationPrincipal User currentUser) {
        TypeResponse response = typeService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Type created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all types")
    public ResponseEntity<ApiResponse<List<TypeResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Types retrieved", typeService.getAll()));
    }
}
