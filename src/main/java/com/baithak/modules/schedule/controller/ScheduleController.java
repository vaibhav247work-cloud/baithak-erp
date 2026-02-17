package com.baithak.modules.schedule.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.schedule.dto.ScheduleRequest;
import com.baithak.modules.schedule.dto.ScheduleResponse;
import com.baithak.modules.schedule.service.ScheduleService;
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
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@Tag(name = "Schedule Management", description = "Baithak Schedule APIs")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create a new schedule", description = "Validates no time overlap for same Baithak + day")
    public ResponseEntity<ApiResponse<ScheduleResponse>> create(
            @Valid @RequestBody ScheduleRequest request,
            @AuthenticationPrincipal User currentUser) {
        ScheduleResponse response = scheduleService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Schedule created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all schedules")
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Schedules retrieved", scheduleService.getAll()));
    }

    @GetMapping("/baithak/{id}")
    @Operation(summary = "Get schedules for a specific Baithak")
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> getByBaithakId(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.success("Schedules retrieved", scheduleService.getByBaithakId(id)));
    }
}
