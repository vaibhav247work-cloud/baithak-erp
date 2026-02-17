package com.baithak.modules.schedule.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.schedule.dto.TypeRequest;
import com.baithak.modules.schedule.dto.TypeResponse;
import com.baithak.modules.schedule.entity.Type;
import com.baithak.modules.schedule.repository.TypeRepository;
import com.baithak.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TypeService {

    private final TypeRepository typeRepository;

    @Transactional
    public TypeResponse create(TypeRequest request, User currentUser) {
        if (typeRepository.existsByTypeName(request.typeName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Type '" + request.typeName() + "' already exists");
        }
        Type type = new Type();
        type.setTypeName(request.typeName());
        type.setDescription(request.description());
        type.setCreatedBy(currentUser.getUserId());
        type = typeRepository.save(type);
        log.info("Type created: '{}' by {}", type.getTypeName(), currentUser.getEmail());
        return toResponse(type);
    }

    @Transactional(readOnly = true)
    public List<TypeResponse> getAll() {
        return typeRepository.findAll().stream().map(TypeService::toResponse).collect(Collectors.toList());
    }

    public static TypeResponse toResponse(Type t) {
        return new TypeResponse(t.getTypeId(), t.getTypeName(), t.getDescription(), t.getIsActive());
    }
}
