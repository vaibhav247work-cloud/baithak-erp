package com.baithak.modules.baithak.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithak.dto.ApprovalRequest;
import com.baithak.modules.baithak.dto.BaithakRequest;
import com.baithak.modules.baithak.dto.BaithakResponse;
import com.baithak.modules.baithak.entity.ApproveStatus;
import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.modules.baithak.entity.BaithakType;
import com.baithak.modules.baithak.repository.BaithakRepository;
import com.baithak.modules.baithakroom.entity.Baithakroom;
import com.baithak.modules.baithakroom.repository.BaithakroomRepository;
import com.baithak.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * BaithakService — CRUD + approval workflow for Baithak (class/session group).
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class BaithakService {

    private final BaithakRepository baithakRepository;
    private final BaithakroomRepository baithakroomRepository;

    /**
     * Create a new Baithak. Always starts at Pending status.
     */
    @Transactional
    public BaithakResponse create(BaithakRequest request, User currentUser) {
        // Validate unique name
        if (baithakRepository.existsByBaithakName(request.baithakName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Baithak with name '" + request.baithakName() + "' already exists");
        }

        Baithak baithak = new Baithak();
        baithak.setBaithakName(request.baithakName());
        baithak.setBaithakType(request.baithakType());
        baithak.setApproveStatus(ApproveStatus.Pending);

        // Validate and set baithakroom if provided
        if (request.baithakroomId() != null) {
            Baithakroom room = baithakroomRepository.findById(request.baithakroomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Baithakroom", "baithakroomId",
                            request.baithakroomId()));
            if (!room.getIsActive()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Cannot assign to inactive baithakroom");
            }
            baithak.setBaithakroom(room);
        }

        // Validate SUB_BAL requires a parent that is MAIN + Approved
        if (request.baithakType() == BaithakType.SUB_BAL) {
            if (request.parentBaithakId() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "SUB_BAL baithak requires a parent_baithak_id");
            }
            Baithak parent = findByIdOrThrow(request.parentBaithakId());
            if (parent.getBaithakType() != BaithakType.MAIN) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Parent baithak must be of type MAIN");
            }
            if (parent.getApproveStatus() != ApproveStatus.Approved) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Parent baithak must be Approved");
            }
            baithak.setParentBaithak(parent);
        } else if (request.parentBaithakId() != null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "MAIN baithak cannot have a parent_baithak_id");
        }

        mapOptionalFields(request, baithak);
        baithak.setCreatedBy(currentUser.getUserId());
        baithak = baithakRepository.save(baithak);

        log.info("Baithak created: '{}' (type={}, status=Pending) by {}",
                baithak.getBaithakName(), baithak.getBaithakType(), currentUser.getEmail());
        return toResponse(baithak);
    }

    /**
     * Get all baithaks.
     */
    @Transactional(readOnly = true)
    public List<BaithakResponse> getAll() {
        return baithakRepository.findAll().stream()
                .map(BaithakService::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get baithak by ID.
     */
    @Transactional(readOnly = true)
    public BaithakResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    /**
     * Update an existing baithak.
     */
    @Transactional
    public BaithakResponse update(Integer id, BaithakRequest request, User currentUser) {
        Baithak baithak = findByIdOrThrow(id);

        // Validate name uniqueness if changed
        if (!baithak.getBaithakName().equals(request.baithakName())
                && baithakRepository.existsByBaithakName(request.baithakName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Baithak with name '" + request.baithakName() + "' already exists");
        }

        baithak.setBaithakName(request.baithakName());
        baithak.setBaithakType(request.baithakType());

        // Validate and set baithakroom if provided
        if (request.baithakroomId() != null) {
            Baithakroom room = baithakroomRepository.findById(request.baithakroomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Baithakroom", "baithakroomId",
                            request.baithakroomId()));
            if (!room.getIsActive()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Cannot assign to inactive baithakroom");
            }
            baithak.setBaithakroom(room);
        } else {
            baithak.setBaithakroom(null);
        }

        // Validate SUB_BAL parent
        if (request.baithakType() == BaithakType.SUB_BAL) {
            if (request.parentBaithakId() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "SUB_BAL baithak requires a parent_baithak_id");
            }
            Baithak parent = findByIdOrThrow(request.parentBaithakId());
            if (parent.getBaithakId().equals(baithak.getBaithakId())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Baithak cannot be its own parent");
            }
            if (parent.getBaithakType() != BaithakType.MAIN) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Parent baithak must be of type MAIN");
            }
            if (parent.getApproveStatus() != ApproveStatus.Approved) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Parent baithak must be Approved");
            }
            baithak.setParentBaithak(parent);
        } else {
            baithak.setParentBaithak(null);
        }

        mapOptionalFields(request, baithak);
        baithak.setUpdatedBy(currentUser.getUserId());
        baithak = baithakRepository.save(baithak);

        log.info("Baithak updated: '{}' by {}", baithak.getBaithakName(), currentUser.getEmail());
        return toResponse(baithak);
    }

    /**
     * Change approval status with state machine enforcement.
     * Valid transitions:
     * Pending → Approved | Rejected
     * Approved → Deactive
     * Rejected → Pending
     */
    @Transactional
    public BaithakResponse approve(Integer id, ApprovalRequest request, User currentUser) {
        Baithak baithak = findByIdOrThrow(id);
        ApproveStatus current = baithak.getApproveStatus();
        ApproveStatus target = request.approveStatus();

        boolean valid = switch (current) {
            case Pending -> target == ApproveStatus.Approved || target == ApproveStatus.Rejected;
            case Approved -> target == ApproveStatus.Deactive;
            case Rejected -> target == ApproveStatus.Pending;
            case Deactive -> false;
        };

        if (!valid) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Invalid status transition: " + current + " → " + target);
        }

        baithak.setApproveStatus(target);
        baithak.setUpdatedBy(currentUser.getUserId());
        baithak = baithakRepository.save(baithak);

        log.info("Baithak '{}' status changed: {} → {} by {}",
                baithak.getBaithakName(), current, target, currentUser.getEmail());
        return toResponse(baithak);
    }

    /**
     * List sub-baithaks (children) of a parent baithak.
     */
    @Transactional(readOnly = true)
    public List<BaithakResponse> getChildren(Integer parentId) {
        // Validate parent exists
        findByIdOrThrow(parentId);
        return baithakRepository.findByParentBaithak_BaithakId(parentId).stream()
                .map(BaithakService::toResponse)
                .collect(Collectors.toList());
    }

    // ---- Helper methods ----

    private Baithak findByIdOrThrow(Integer id) {
        return baithakRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", id));
    }

    private void mapOptionalFields(BaithakRequest request, Baithak entity) {
        entity.setMukhyaSadsyaName(request.mukhyaSadsyaName());
        entity.setContactMobile(request.contactMobile());
        entity.setContactEmail(request.contactEmail());
        entity.setRegistrationDate(request.registrationDate());
        entity.setTotalMale(request.totalMale() != null ? request.totalMale() : 0);
        entity.setTotalFemale(request.totalFemale() != null ? request.totalFemale() : 0);
    }

    /**
     * Convert entity to response DTO.
     */
    public static BaithakResponse toResponse(Baithak baithak) {
        return new BaithakResponse(
                baithak.getBaithakId(),
                baithak.getBaithakName(),
                baithak.getBaithakType(),
                baithak.getApproveStatus(),
                baithak.getParentBaithak() != null ? baithak.getParentBaithak().getBaithakId() : null,
                baithak.getParentBaithak() != null ? baithak.getParentBaithak().getBaithakName() : null,
                baithak.getBaithakroom() != null ? baithak.getBaithakroom().getBaithakroomId() : null,
                baithak.getBaithakroom() != null ? baithak.getBaithakroom().getRoomName() : null,
                baithak.getMukhyaSadsyaName(),
                baithak.getContactMobile(),
                baithak.getContactEmail(),
                baithak.getRegistrationDate(),
                baithak.getTotalMale(),
                baithak.getTotalFemale(),
                baithak.getIsActive(),
                baithak.getCreatedAt(),
                baithak.getUpdatedAt());
    }
}
