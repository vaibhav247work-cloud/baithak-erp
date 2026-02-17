package com.baithak.modules.schedule.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.schedule.dto.*;
import com.baithak.modules.schedule.service.SessionService;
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
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Session Management", description = "Baithak Session & Attendance APIs")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a session", description = "Validates teacher specialization + double-booking")
    public ResponseEntity<ApiResponse<SessionResponse>> create(
            @Valid @RequestBody SessionRequest request,
            @AuthenticationPrincipal User currentUser) {
        SessionResponse response = sessionService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Session created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all sessions")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Sessions retrieved", sessionService.getAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get session by ID")
    public ResponseEntity<ApiResponse<SessionResponse>> getById(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.success("Session retrieved", sessionService.getById(id)));
    }

    @PutMapping("/{id}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Update a session")
    public ResponseEntity<ApiResponse<SessionResponse>> update(
            @PathVariable int id,
            @Valid @RequestBody SessionRequest request,
            @AuthenticationPrincipal User currentUser) {
        SessionResponse response = sessionService.update(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Session updated successfully", response));
    }

    @PostMapping("/{id}/attendance")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "NIRUPANKARTE" })
    @Operation(summary = "Mark attendance for a teacher")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @PathVariable int id,
            @Valid @RequestBody AttendanceRequest request,
            @AuthenticationPrincipal User currentUser) {
        AttendanceResponse response = sessionService.markAttendance(id, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance marked", response));
    }

    @GetMapping("/{id}/attendance")
    @Operation(summary = "Get attendance for a session")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendance(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved", sessionService.getAttendance(id)));
    }
}
