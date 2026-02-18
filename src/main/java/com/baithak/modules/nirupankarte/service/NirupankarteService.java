package com.baithak.modules.nirupankarte.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.nirupankarte.dto.NirupankarteRequest;
import com.baithak.modules.nirupankarte.dto.NirupankarteResponse;
import com.baithak.modules.nirupankarte.dto.NirupankarteUpdateRequest;
import com.baithak.modules.nirupankarte.entity.Nirupankarte;
import com.baithak.modules.nirupankarte.repository.NirupankarteRepository;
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

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * NirupankarteService — creates user + credentials + NIRUPANKARTE role +
 * nirupankarte record.
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class NirupankarteService {

    private final NirupankarteRepository nirupankarteRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create a new Nirupankarte (user + nirupankarte) in a single transaction.
     */
    @Transactional
    public NirupankarteResponse create(NirupankarteRequest request, User currentUser) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Email already exists: " + request.email());
        }

        // Validate lecture_roll uniqueness
        if (nirupankarteRepository.existsByLectureRoll(request.lectureRoll())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Lecture roll already exists: " + request.lectureRoll());
        }

        // Resolve NIRUPANKARTE role
        Set<Role> roles = roleRepository.findByRoleNameIn(Set.of(Role.NIRUPANKARTE));
        if (roles.isEmpty()) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
                    "NIRUPANKARTE role not found in database");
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

        // 3. Create Nirupankarte record
        Nirupankarte nirupankarte = new Nirupankarte();
        nirupankarte.setUser(user);
        nirupankarte.setLectureRoll(request.lectureRoll());
        nirupankarte.setSpecialization(request.specialization());
        nirupankarte.setExperienceYears(request.experienceYears() != null ? request.experienceYears() : 0);
        nirupankarte.setQualification(request.qualification());
        nirupankarte.setCreatedBy(currentUser.getUserId());

        nirupankarte = nirupankarteRepository.save(nirupankarte);

        log.info("Nirupankarte created: {} (roll={}) by {}",
                user.getEmail(), nirupankarte.getLectureRoll(), currentUser.getEmail());
        return toResponse(nirupankarte);
    }

    @Transactional(readOnly = true)
    public List<NirupankarteResponse> getAll() {
        return nirupankarteRepository.findAll().stream()
                .map(NirupankarteService::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public NirupankarteResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public NirupankarteResponse update(Integer id, NirupankarteUpdateRequest request, User currentUser) {
        Nirupankarte nirupankarte = findByIdOrThrow(id);
        User user = nirupankarte.getUser();

        // Update user fields
        if (request.firstName() != null)
            user.setFirstName(request.firstName());
        if (request.lastName() != null)
            user.setLastName(request.lastName());
        if (request.mobile() != null)
            user.setMobile(request.mobile());
        user.setUpdatedBy(currentUser.getUserId());
        userRepository.save(user);

        // Update nirupankarte fields
        if (request.specialization() != null)
            nirupankarte.setSpecialization(request.specialization());
        if (request.experienceYears() != null)
            nirupankarte.setExperienceYears(request.experienceYears());
        if (request.qualification() != null)
            nirupankarte.setQualification(request.qualification());

        nirupankarte.setUpdatedBy(currentUser.getUserId());
        nirupankarte = nirupankarteRepository.save(nirupankarte);

        log.info("Nirupankarte updated: {} by {}", user.getEmail(), currentUser.getEmail());
        return toResponse(nirupankarte);
    }

    private Nirupankarte findByIdOrThrow(Integer id) {
        return nirupankarteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nirupankarte", "nirupankarteId", id));
    }

    public static NirupankarteResponse toResponse(Nirupankarte n) {
        User user = n.getUser();
        return new NirupankarteResponse(
                n.getNirupankarteId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobile(),
                n.getLectureRoll(),
                n.getSpecialization(),
                n.getExperienceYears(),
                n.getQualification(),
                n.getIsActive(),
                n.getCreatedAt(),
                n.getUpdatedAt());
    }
}
