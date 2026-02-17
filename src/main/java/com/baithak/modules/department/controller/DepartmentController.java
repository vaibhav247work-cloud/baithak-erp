package com.baithak.modules.department.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.department.dto.DepartmentRequest;
import com.baithak.modules.department.dto.DepartmentResponse;
import com.baithak.modules.department.service.DepartmentService;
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
 * Department Controller — CRUD endpoints for departments.
 */
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Tag(name = "Department Management", description = "Department CRUD APIs")
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new department")
    public ResponseEntity<ApiResponse<DepartmentResponse>> create(
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        DepartmentResponse response = departmentService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Department created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all departments")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAll() {
        List<DepartmentResponse> depts = departmentService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Departments retrieved", depts));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getById(@PathVariable int id) {
        DepartmentResponse dept = departmentService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Department retrieved", dept));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update a department")
    public ResponseEntity<ApiResponse<DepartmentResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        DepartmentResponse response = departmentService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Department updated successfully", response));
    }
}
