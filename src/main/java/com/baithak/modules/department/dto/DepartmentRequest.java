package com.baithak.modules.department.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating or updating a Department.
 */
public record DepartmentRequest(

        @NotBlank(message = "Department name is required") @JsonProperty("dept_name") String deptName,

        String description) {
}
