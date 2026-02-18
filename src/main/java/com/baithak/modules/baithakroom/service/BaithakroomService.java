package com.baithak.modules.baithakroom.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithak.repository.BaithakRepository;
import com.baithak.modules.baithakroom.dto.BaithakroomRequest;
import com.baithak.modules.baithakroom.dto.BaithakroomResponse;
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
 * BaithakroomService — CRUD operations for baithakrooms (physical locations).
 */
@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class BaithakroomService {

    private final BaithakroomRepository baithakroomRepository;
    private final BaithakRepository baithakRepository;

    /**
     * Create a new Baithakroom.
     */
    @Transactional
    public BaithakroomResponse create(BaithakroomRequest request, User currentUser) {
        // Validate room name uniqueness
        if (baithakroomRepository.existsByRoomName(request.roomName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Baithakroom with name '" + request.roomName() + "' already exists");
        }

        Baithakroom room = new Baithakroom();
        mapRequestToEntity(request, room);
        room.setCreatedBy(currentUser.getUserId());
        room = baithakroomRepository.save(room);

        log.info("Baithakroom created: '{}' by {}", room.getRoomName(), currentUser.getEmail());
        return toResponse(room);
    }

    /**
     * Get all baithakrooms.
     */
    @Transactional(readOnly = true)
    public List<BaithakroomResponse> getAll() {
        return baithakroomRepository.findAll().stream()
                .map(BaithakroomService::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a baithakroom by ID.
     */
    @Transactional(readOnly = true)
    public BaithakroomResponse getById(Integer id) {
        Baithakroom room = findByIdOrThrow(id);
        return toResponse(room);
    }

    /**
     * Update an existing baithakroom.
     */
    @Transactional
    public BaithakroomResponse update(Integer id, BaithakroomRequest request, User currentUser) {
        Baithakroom room = findByIdOrThrow(id);

        // Validate room name uniqueness if changed
        if (!room.getRoomName().equals(request.roomName())
                && baithakroomRepository.existsByRoomName(request.roomName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Baithakroom with name '" + request.roomName() + "' already exists");
        }

        mapRequestToEntity(request, room);
        room.setUpdatedBy(currentUser.getUserId());
        room = baithakroomRepository.save(room);

        log.info("Baithakroom updated: '{}' by {}", room.getRoomName(), currentUser.getEmail());
        return toResponse(room);
    }

    /**
     * Deactivate a baithakroom (soft delete).
     */
    @Transactional
    public BaithakroomResponse deactivate(Integer id, User currentUser) {
        Baithakroom room = findByIdOrThrow(id);

        if (!room.getIsActive()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Baithakroom is already deactivated");
        }

        room.setIsActive(false);
        room.setUpdatedBy(currentUser.getUserId());
        room = baithakroomRepository.save(room);

        log.info("Baithakroom deactivated: '{}' by {}", room.getRoomName(), currentUser.getEmail());
        return toResponse(room);
    }

    /**
     * Delete a baithakroom (hard delete).
     * Fails with 409 Conflict if any Baithak references this room.
     */
    @Transactional
    public void delete(Integer id) {
        Baithakroom room = findByIdOrThrow(id);

        if (baithakRepository.existsByBaithakroom_BaithakroomId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Cannot delete baithakroom '" + room.getRoomName()
                            + "' — it is referenced by one or more Baithaks");
        }

        baithakroomRepository.delete(room);
        log.info("Baithakroom deleted: '{}'", room.getRoomName());
    }

    // ---- Helper methods ----

    private Baithakroom findByIdOrThrow(Integer id) {
        return baithakroomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Baithakroom", "baithakroomId", id));
    }

    private void mapRequestToEntity(BaithakroomRequest request, Baithakroom entity) {
        entity.setRoomName(request.roomName());
        entity.setDistrict(request.district());
        entity.setVillageCity(request.villageCity());
        entity.setAddress(request.address());
        entity.setState(request.state());
        entity.setPincode(request.pincode());
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setCapacity(request.capacity());
        entity.setInternetType(request.internetType());
        entity.setInternetSpeedMbps(request.internetSpeedMbps());
    }

    /**
     * Convert entity to response DTO.
     */
    public static BaithakroomResponse toResponse(Baithakroom room) {
        return new BaithakroomResponse(
                room.getBaithakroomId(),
                room.getRoomName(),
                room.getDistrict(),
                room.getVillageCity(),
                room.getAddress(),
                room.getState(),
                room.getPincode(),
                room.getLatitude(),
                room.getLongitude(),
                room.getCapacity(),
                room.getInternetType(),
                room.getInternetSpeedMbps(),
                room.getIsActive(),
                room.getCreatedAt(),
                room.getUpdatedAt());
    }
}
