package com.baithak.modules.department.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.department.dto.DepartmentRequest;
import com.baithak.modules.department.dto.DepartmentResponse;
import com.baithak.modules.department.entity.Department;
import com.baithak.modules.department.repository.DepartmentRepository;
import com.baithak.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DepartmentService — CRUD for departments.
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional
    public DepartmentResponse create(DepartmentRequest request, User currentUser) {
        if (departmentRepository.existsByDeptName(request.deptName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Department with name '" + request.deptName() + "' already exists");
        }

        Department dept = new Department();
        dept.setDeptName(request.deptName());
        dept.setDescription(request.description());
        dept.setCreatedBy(currentUser.getUserId());
        dept = departmentRepository.save(dept);

        log.info("Department created: '{}' by {}", dept.getDeptName(), currentUser.getEmail());
        return toResponse(dept);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream()
                .map(DepartmentService::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public DepartmentResponse update(Integer id, DepartmentRequest request, User currentUser) {
        Department dept = findByIdOrThrow(id);

        if (!dept.getDeptName().equals(request.deptName())
                && departmentRepository.existsByDeptName(request.deptName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Department with name '" + request.deptName() + "' already exists");
        }

        dept.setDeptName(request.deptName());
        dept.setDescription(request.description());
        dept.setUpdatedBy(currentUser.getUserId());
        dept = departmentRepository.save(dept);

        log.info("Department updated: '{}' by {}", dept.getDeptName(), currentUser.getEmail());
        return toResponse(dept);
    }

    private Department findByIdOrThrow(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "deptId", id));
    }

    public static DepartmentResponse toResponse(Department dept) {
        return new DepartmentResponse(
                dept.getDeptId(),
                dept.getDeptName(),
                dept.getDescription(),
                dept.getIsActive(),
                dept.getCreatedAt(),
                dept.getUpdatedAt());
    }
}
