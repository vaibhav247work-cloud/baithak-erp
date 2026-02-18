package com.baithak.modules.infrastructure.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithakroom.entity.Baithakroom;
import com.baithak.modules.baithakroom.repository.BaithakroomRepository;
import com.baithak.modules.infrastructure.dto.*;
import com.baithak.modules.infrastructure.entity.*;
import com.baithak.modules.infrastructure.repository.*;
import com.baithak.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class InfraService {

    private final InfrastructureCategoryRepository categoryRepository;
    private final InfrastructureItemRepository itemRepository;
    private final BaithakroomInfrastructureRepository roomInfraRepository;
    private final BaithakroomRepository baithakroomRepository;

    // ── Category CRUD ──

    @Transactional
    public InfraCategoryResponse createCategory(InfraCategoryRequest request, User currentUser) {
        if (categoryRepository.existsByCategoryName(request.categoryName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Category '" + request.categoryName() + "' already exists");
        }
        InfrastructureCategory cat = new InfrastructureCategory();
        cat.setCategoryName(request.categoryName());
        cat.setDescription(request.description());
        cat.setCreatedBy(currentUser.getUserId());
        cat = categoryRepository.save(cat);
        log.info("Infra category created: '{}' by {}", cat.getCategoryName(), currentUser.getEmail());
        return toCategoryResponse(cat);
    }

    @Transactional(readOnly = true)
    public List<InfraCategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(InfraService::toCategoryResponse).collect(Collectors.toList());
    }

    // ── Item CRUD ──

    @Transactional
    public InfraItemResponse createItem(InfraItemRequest request, User currentUser) {
        InfrastructureCategory cat = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", request.categoryId()));
        if (itemRepository.existsByItemNameAndCategory_CategoryId(request.itemName(), request.categoryId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Item '" + request.itemName() + "' already exists in this category");
        }
        InfrastructureItem item = new InfrastructureItem();
        item.setCategory(cat);
        item.setItemName(request.itemName());
        item.setDescription(request.description());
        item.setCreatedBy(currentUser.getUserId());
        item = itemRepository.save(item);
        log.info("Infra item created: '{}' in '{}' by {}", item.getItemName(), cat.getCategoryName(),
                currentUser.getEmail());
        return toItemResponse(item);
    }

    @Transactional(readOnly = true)
    public List<InfraItemResponse> getAllItems() {
        return itemRepository.findAll().stream().map(InfraService::toItemResponse).collect(Collectors.toList());
    }

    // ── Room Infrastructure assignment ──

    @Transactional
    public RoomInfraResponse assignToRoom(Integer baithakroomId, RoomInfraRequest request, User currentUser) {
        Baithakroom room = baithakroomRepository.findById(baithakroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Baithakroom", "baithakroomId", baithakroomId));
        InfrastructureItem item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ResourceNotFoundException("InfrastructureItem", "itemId", request.itemId()));

        if (roomInfraRepository.existsByBaithakroom_BaithakroomIdAndItem_ItemId(baithakroomId, request.itemId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Item '" + item.getItemName() + "' already assigned to this room");
        }

        BaithakroomInfrastructure infra = new BaithakroomInfrastructure();
        infra.setBaithakroom(room);
        infra.setItem(item);
        infra.setQuantity(request.quantity());
        if (request.conditionStatus() != null)
            infra.setConditionStatus(request.conditionStatus());
        infra.setNotes(request.notes());
        infra.setCreatedBy(currentUser.getUserId());
        infra = roomInfraRepository.save(infra);
        log.info("Infra assigned: '{}' x{} to room {} by {}", item.getItemName(), request.quantity(), baithakroomId,
                currentUser.getEmail());
        return toRoomInfraResponse(infra);
    }

    @Transactional(readOnly = true)
    public List<RoomInfraResponse> getRoomInfrastructure(Integer baithakroomId) {
        baithakroomRepository.findById(baithakroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Baithakroom", "baithakroomId", baithakroomId));
        return roomInfraRepository.findByBaithakroom_BaithakroomId(baithakroomId).stream()
                .map(InfraService::toRoomInfraResponse).collect(Collectors.toList());
    }

    @Transactional
    public RoomInfraResponse updateRoomInfra(Integer baithakroomId, Integer infraId, RoomInfraRequest request,
            User currentUser) {
        BaithakroomInfrastructure infra = roomInfraRepository.findById(infraId)
                .orElseThrow(() -> new ResourceNotFoundException("BaithakroomInfrastructure", "infraId", infraId));
        if (!infra.getBaithakroom().getBaithakroomId().equals(baithakroomId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Infrastructure record does not belong to this room");
        }
        infra.setQuantity(request.quantity());
        if (request.conditionStatus() != null)
            infra.setConditionStatus(request.conditionStatus());
        if (request.notes() != null)
            infra.setNotes(request.notes());
        infra.setUpdatedBy(currentUser.getUserId());
        infra = roomInfraRepository.save(infra);
        return toRoomInfraResponse(infra);
    }

    @Transactional
    public void deleteRoomInfra(Integer baithakroomId, Integer infraId) {
        BaithakroomInfrastructure infra = roomInfraRepository.findById(infraId)
                .orElseThrow(() -> new ResourceNotFoundException("BaithakroomInfrastructure", "infraId", infraId));
        if (!infra.getBaithakroom().getBaithakroomId().equals(baithakroomId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Infrastructure record does not belong to this room");
        }
        roomInfraRepository.delete(infra);
        log.info("Infra removed: id={} from room {}", infraId, baithakroomId);
    }

    // ── Mappers ──

    public static InfraCategoryResponse toCategoryResponse(InfrastructureCategory c) {
        return new InfraCategoryResponse(c.getCategoryId(), c.getCategoryName(), c.getDescription(), c.getIsActive());
    }

    public static InfraItemResponse toItemResponse(InfrastructureItem i) {
        return new InfraItemResponse(i.getItemId(), i.getCategory().getCategoryId(),
                i.getCategory().getCategoryName(), i.getItemName(), i.getDescription(), i.getIsActive());
    }

    public static RoomInfraResponse toRoomInfraResponse(BaithakroomInfrastructure ri) {
        return new RoomInfraResponse(ri.getInfraId(), ri.getBaithakroom().getBaithakroomId(),
                ri.getItem().getItemId(), ri.getItem().getItemName(),
                ri.getItem().getCategory().getCategoryName(),
                ri.getQuantity(), ri.getConditionStatus(), ri.getNotes());
    }
}
