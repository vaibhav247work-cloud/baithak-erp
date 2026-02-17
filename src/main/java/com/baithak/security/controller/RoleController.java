package com.baithak.security.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.security.annotation.RoleRequired;
import com.baithak.security.entity.Role;
import com.baithak.security.repository.RoleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Role Management Controller — read-only endpoints for roles.
 */
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "Role lookup APIs")
public class RoleController {

    private final RoleRepository roleRepository;

    @GetMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Get all roles", description = "List all available roles in the system")
    public ResponseEntity<ApiResponse<List<Role>>> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Roles retrieved", roles));
    }
}
