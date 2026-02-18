package com.baithak.modules.staff.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.department.entity.Department;
import com.baithak.modules.department.repository.DepartmentRepository;
import com.baithak.modules.staff.dto.StaffRequest;
import com.baithak.modules.staff.dto.StaffResponse;
import com.baithak.modules.staff.dto.StaffUpdateRequest;
import com.baithak.modules.staff.entity.Staff;
import com.baithak.modules.staff.repository.StaffRepository;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.entity.UserCredential;
import com.baithak.security.repository.RoleRepository;
import com.baithak.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * StaffService — creates user + credentials + STAFF role + staff record in a
 * single transaction.
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create a new staff member (user + staff) in a single transaction.
     */
    @Transactional
    public StaffResponse create(StaffRequest request, User currentUser) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Email already exists: " + request.email());
        }

        // Validate department if provided
        Department department = null;
        if (request.deptId() != null) {
            department = departmentRepository.findById(request.deptId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "deptId", request.deptId()));
        }

        // Resolve STAFF role
        Set<Role> roles = roleRepository.findByRoleNameIn(Set.of(Role.STAFF));
        if (roles.isEmpty()) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
                    "STAFF role not found in database");
        }

        // 1. Create User
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setMobile(request.mobile());
        user.setIsActive(true);
        user.setCreatedBy(currentUser.getUserId());
        user.setRoles(roles);

        // 2. Create Credential
        UserCredential credential = new UserCredential();
        credential.setUser(user);
        credential.setPasswordHash(passwordEncoder.encode(request.password()));
        credential.setHashAlgo("BCRYPT");
        credential.setFailedLoginAttempts(0);
        credential.setAccountLocked(false);
        user.setCredential(credential);

        user = userRepository.save(user);

        // 3. Create Staff record
        Staff staff = new Staff();
        staff.setUser(user);
        staff.setDesignation(request.designation());
        staff.setDepartment(department);
        staff.setSalary(request.salary() != null ? request.salary() : BigDecimal.ZERO);
        staff.setDateOfJoining(request.dateOfJoining());
        staff.setCreatedBy(currentUser.getUserId());

        staff = staffRepository.save(staff);

        log.info("Staff created: {} ({}) by {}", user.getEmail(), request.designation(), currentUser.getEmail());
        return toResponse(staff);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAll() {
        return staffRepository.findAll().stream()
                .map(StaffService::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StaffResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public StaffResponse update(Integer id, StaffUpdateRequest request, User currentUser) {
        Staff staff = findByIdOrThrow(id);
        User user = staff.getUser();

        // Update user fields
        if (request.firstName() != null)
            user.setFirstName(request.firstName());
        if (request.lastName() != null)
            user.setLastName(request.lastName());
        if (request.mobile() != null)
            user.setMobile(request.mobile());
        user.setUpdatedBy(currentUser.getUserId());
        userRepository.save(user);

        // Update staff fields
        if (request.designation() != null)
            staff.setDesignation(request.designation());
        if (request.salary() != null)
            staff.setSalary(request.salary());
        if (request.dateOfJoining() != null)
            staff.setDateOfJoining(request.dateOfJoining());

        if (request.deptId() != null) {
            Department dept = departmentRepository.findById(request.deptId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "deptId", request.deptId()));
            staff.setDepartment(dept);
        }

        staff.setUpdatedBy(currentUser.getUserId());
        staff = staffRepository.save(staff);

        log.info("Staff updated: {} by {}", user.getEmail(), currentUser.getEmail());
        return toResponse(staff);
    }

    @Transactional
    public StaffResponse deactivate(Integer id, User currentUser) {
        Staff staff = findByIdOrThrow(id);

        if (!staff.getIsActive()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Staff is already deactivated");
        }

        staff.setIsActive(false);
        staff.setUpdatedBy(currentUser.getUserId());
        staff = staffRepository.save(staff);

        log.info("Staff deactivated: {} by {}", staff.getUser().getEmail(), currentUser.getEmail());
        return toResponse(staff);
    }

    private Staff findByIdOrThrow(Integer id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff", "staffId", id));
    }

    public static StaffResponse toResponse(Staff staff) {
        User user = staff.getUser();
        Department dept = staff.getDepartment();
        return new StaffResponse(
                staff.getStaffId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobile(),
                staff.getDesignation(),
                dept != null ? dept.getDeptId() : null,
                dept != null ? dept.getDeptName() : null,
                staff.getSalary(),
                staff.getDateOfJoining(),
                staff.getIsActive(),
                staff.getCreatedAt(),
                staff.getUpdatedAt());
    }
}
