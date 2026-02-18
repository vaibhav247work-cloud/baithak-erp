package com.baithak.modules.schedule.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithak.entity.ApproveStatus;
import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.modules.baithak.repository.BaithakRepository;
import com.baithak.modules.schedule.dto.ScheduleRequest;
import com.baithak.modules.schedule.dto.ScheduleResponse;
import com.baithak.modules.schedule.entity.BaithakSchedule;
import com.baithak.modules.schedule.entity.Type;
import com.baithak.modules.schedule.repository.BaithakScheduleRepository;
import com.baithak.modules.schedule.repository.TypeRepository;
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
public class ScheduleService {

        private final BaithakScheduleRepository scheduleRepository;
        private final BaithakRepository baithakRepository;
        private final TypeRepository typeRepository;

        @Transactional
        public ScheduleResponse create(ScheduleRequest request, User currentUser) {
                // Validate Baithak exists and is Approved
                Baithak baithak = baithakRepository.findById(request.baithakId())
                                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId",
                                                request.baithakId()));
                if (baithak.getApproveStatus() != ApproveStatus.Approved) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                                        "Cannot create schedule for unapproved Baithak");
                }

                // Validate Type exists
                Type type = typeRepository.findById(request.typeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Type", "typeId", request.typeId()));

                // Validate end_time > start_time
                if (!request.endTime().isAfter(request.startTime())) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                                        "End time must be after start time");
                }

                // Overlap detection
                long overlaps = scheduleRepository.countOverlapping(
                                request.baithakId(), request.dayOfWeek(), request.startTime(), request.endTime());
                if (overlaps > 0) {
                        throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                                        "Schedule overlaps with an existing active schedule for this Baithak on "
                                                        + request.dayOfWeek());
                }

                BaithakSchedule schedule = new BaithakSchedule();
                schedule.setBaithak(baithak);
                schedule.setType(type);
                schedule.setDayOfWeek(request.dayOfWeek());
                schedule.setStartTime(request.startTime());
                schedule.setEndTime(request.endTime());
                schedule.setCreatedBy(currentUser.getUserId());
                schedule = scheduleRepository.save(schedule);

                log.info("Schedule created: {} {} {}-{} for '{}' by {}",
                                request.dayOfWeek(), type.getTypeName(), request.startTime(), request.endTime(),
                                baithak.getBaithakName(), currentUser.getEmail());
                return toResponse(schedule);
        }

        @Transactional(readOnly = true)
        public List<ScheduleResponse> getAll() {
                return scheduleRepository.findAll().stream().map(ScheduleService::toResponse)
                                .collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public List<ScheduleResponse> getByBaithakId(Integer baithakId) {
                return scheduleRepository.findByBaithak_BaithakId(baithakId).stream()
                                .map(ScheduleService::toResponse).collect(Collectors.toList());
        }

        public static ScheduleResponse toResponse(BaithakSchedule s) {
                return new ScheduleResponse(
                                s.getScheduleId(),
                                s.getBaithak().getBaithakId(),
                                s.getBaithak().getBaithakName(),
                                s.getType().getTypeId(),
                                s.getType().getTypeName(),
                                s.getDayOfWeek(),
                                s.getStartTime(),
                                s.getEndTime(),
                                s.getIsActive());
        }
}
