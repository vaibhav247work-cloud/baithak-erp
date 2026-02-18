package com.baithak.modules.sadsya.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithak.entity.ApproveStatus;
import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.modules.baithak.repository.BaithakRepository;
import com.baithak.modules.sadsya.dto.*;
import com.baithak.modules.sadsya.entity.Sadsya;
import com.baithak.modules.sadsya.entity.SadsyaTransferHistory;
import com.baithak.modules.sadsya.repository.SadsyaRepository;
import com.baithak.modules.sadsya.repository.SadsyaTransferHistoryRepository;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * SadsyaService — creates user + SADSYA role + sadsya record, handles
 * transfers.
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class SadsyaService {

    private final SadsyaRepository sadsyaRepository;
    private final SadsyaTransferHistoryRepository transferHistoryRepository;
    private final BaithakRepository baithakRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create a new Sadsya (user + sadsya) in a single transaction.
     * Target Baithak must be Approved.
     */
    @Transactional
    public SadsyaResponse create(SadsyaRequest request, User currentUser) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Email already exists: " + request.email());
        }

        // Validate sadsya_no uniqueness
        if (sadsyaRepository.existsBySadsyaNo(request.sadsyaNo())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Sadsya number already exists: " + request.sadsyaNo());
        }

        // Validate target Baithak
        Baithak baithak = baithakRepository.findById(request.baithakId())
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", request.baithakId()));
        if (baithak.getApproveStatus() != ApproveStatus.Approved) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Cannot assign sadsya to unapproved Baithak '" + baithak.getBaithakName() + "'");
        }

        // Resolve SADSYA role
        Set<Role> roles = roleRepository.findByRoleNameIn(Set.of(Role.SADSYA));
        if (roles.isEmpty()) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
                    "SADSYA role not found in database");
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

        // 3. Create Sadsya record
        Sadsya sadsya = new Sadsya();
        sadsya.setUser(user);
        sadsya.setSadsyaNo(request.sadsyaNo());
        sadsya.setBaithak(baithak);
        sadsya.setGender(request.gender());
        sadsya.setDateOfBirth(request.dateOfBirth());
        sadsya.setCreatedBy(currentUser.getUserId());

        sadsya = sadsyaRepository.save(sadsya);

        log.info("Sadsya created: {} (no={}) assigned to '{}' by {}",
                user.getEmail(), sadsya.getSadsyaNo(), baithak.getBaithakName(), currentUser.getEmail());
        return toResponse(sadsya);
    }

    @Transactional(readOnly = true)
    public List<SadsyaResponse> getAll() {
        return sadsyaRepository.findAll().stream()
                .map(SadsyaService::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SadsyaResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public SadsyaResponse update(Integer id, SadsyaUpdateRequest request, User currentUser) {
        Sadsya sadsya = findByIdOrThrow(id);
        User user = sadsya.getUser();

        if (request.firstName() != null)
            user.setFirstName(request.firstName());
        if (request.lastName() != null)
            user.setLastName(request.lastName());
        if (request.mobile() != null)
            user.setMobile(request.mobile());
        user.setUpdatedBy(currentUser.getUserId());
        userRepository.save(user);

        if (request.dateOfBirth() != null)
            sadsya.setDateOfBirth(request.dateOfBirth());
        sadsya.setUpdatedBy(currentUser.getUserId());
        sadsya = sadsyaRepository.save(sadsya);

        log.info("Sadsya updated: {} by {}", user.getEmail(), currentUser.getEmail());
        return toResponse(sadsya);
    }

    /**
     * Transfer a Sadsya from their current Baithak to a different Baithak.
     * Uses pessimistic locking (SELECT ... FOR UPDATE) to prevent race conditions.
     * total_male/total_female are manual counts — NOT auto-adjusted.
     */
    @Transactional
    public SadsyaResponse transfer(Integer sadsyaId, TransferRequest request, User currentUser) {
        // Lock sadsya row
        Sadsya sadsya = sadsyaRepository.findByIdForUpdate(sadsyaId)
                .orElseThrow(() -> new ResourceNotFoundException("Sadsya", "sadsyaId", sadsyaId));

        if (!sadsya.getIsActive()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Cannot transfer inactive sadsya");
        }

        Baithak fromBaithak = sadsya.getBaithak();

        // Cannot transfer to same baithak
        if (fromBaithak.getBaithakId().equals(request.toBaithakId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Sadsya is already in this Baithak");
        }

        // Validate target Baithak
        Baithak toBaithak = baithakRepository.findById(request.toBaithakId())
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", request.toBaithakId()));
        if (toBaithak.getApproveStatus() != ApproveStatus.Approved) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Cannot transfer to unapproved Baithak '" + toBaithak.getBaithakName() + "'");
        }

        // Insert transfer history
        SadsyaTransferHistory history = new SadsyaTransferHistory();
        history.setSadsya(sadsya);
        history.setFromBaithak(fromBaithak);
        history.setToBaithak(toBaithak);
        history.setTransferDate(LocalDate.now());
        history.setReason(request.reason());
        history.setTransferredBy(currentUser.getUserId());
        transferHistoryRepository.save(history);

        // Update sadsya's baithak
        sadsya.setBaithak(toBaithak);
        sadsya.setUpdatedBy(currentUser.getUserId());
        sadsya = sadsyaRepository.save(sadsya);

        log.info("Sadsya {} transferred: '{}' → '{}' by {}",
                sadsya.getSadsyaNo(), fromBaithak.getBaithakName(),
                toBaithak.getBaithakName(), currentUser.getEmail());
        return toResponse(sadsya);
    }

    /**
     * Get transfer history for a Sadsya.
     */
    @Transactional(readOnly = true)
    public List<TransferResponse> getTransferHistory(Integer sadsyaId) {
        findByIdOrThrow(sadsyaId); // validate exists
        return transferHistoryRepository.findBySadsya_SadsyaIdOrderByTransferDateDesc(sadsyaId)
                .stream()
                .map(SadsyaService::toTransferResponse)
                .collect(Collectors.toList());
    }

    private Sadsya findByIdOrThrow(Integer id) {
        return sadsyaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sadsya", "sadsyaId", id));
    }

    public static SadsyaResponse toResponse(Sadsya s) {
        User user = s.getUser();
        Baithak baithak = s.getBaithak();
        return new SadsyaResponse(
                s.getSadsyaId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobile(),
                s.getSadsyaNo(),
                baithak.getBaithakId(),
                baithak.getBaithakName(),
                s.getGender(),
                s.getDateOfBirth(),
                s.getIsActive(),
                s.getCreatedAt(),
                s.getUpdatedAt());
    }

    public static TransferResponse toTransferResponse(SadsyaTransferHistory h) {
        return new TransferResponse(
                h.getTransferId(),
                h.getSadsya().getSadsyaId(),
                h.getSadsya().getSadsyaNo(),
                h.getFromBaithak().getBaithakId(),
                h.getFromBaithak().getBaithakName(),
                h.getToBaithak().getBaithakId(),
                h.getToBaithak().getBaithakName(),
                h.getTransferDate(),
                h.getReason(),
                h.getCreatedAt());
    }
}
