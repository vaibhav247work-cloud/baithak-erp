package com.baithak.modules.schedule.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.nirupankarte.entity.Nirupankarte;
import com.baithak.modules.nirupankarte.entity.Specialization;
import com.baithak.modules.nirupankarte.repository.NirupankarteRepository;
import com.baithak.modules.schedule.dto.*;
import com.baithak.modules.schedule.entity.*;
import com.baithak.modules.schedule.repository.BaithakScheduleRepository;
import com.baithak.modules.schedule.repository.BaithakSessionRepository;
import com.baithak.modules.schedule.repository.NirupankarteSessionAttendanceRepository;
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
public class SessionService {

    private final BaithakSessionRepository sessionRepository;
    private final BaithakScheduleRepository scheduleRepository;
    private final NirupankarteRepository nirupankarteRepository;
    private final NirupankarteSessionAttendanceRepository attendanceRepository;

    @Transactional
    public SessionResponse create(SessionRequest request, User currentUser) {
        BaithakSchedule schedule = scheduleRepository.findById(request.scheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", "scheduleId", request.scheduleId()));

        // Unique on schedule+date
        if (sessionRepository.existsBySchedule_ScheduleIdAndSessionDate(request.scheduleId(), request.sessionDate())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Session already exists for this schedule on " + request.sessionDate());
        }

        BaithakSession session = new BaithakSession();
        session.setSchedule(schedule);
        session.setSessionDate(request.sessionDate());
        session.setTopic(request.topic());
        session.setCreatedBy(currentUser.getUserId());

        // Validate and assign primary nirupankarte
        if (request.primaryNirupankarteId() != null) {
            Nirupankarte primary = validateNirupankarte(
                    request.primaryNirupankarteId(), schedule, request);
            session.setPrimaryNirupankarte(primary);
        }

        // Validate and assign substitute nirupankarte
        if (request.substituteNirupankarteId() != null) {
            Nirupankarte sub = validateNirupankarte(
                    request.substituteNirupankarteId(), schedule, request);
            session.setSubstituteNirupankarte(sub);
        }

        session = sessionRepository.save(session);
        log.info("Session created: schedule={}, date={} by {}",
                schedule.getScheduleId(), request.sessionDate(), currentUser.getEmail());
        return toResponse(session);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getAll() {
        return sessionRepository.findAll().stream().map(SessionService::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SessionResponse getById(Integer id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public SessionResponse update(Integer id, SessionRequest request, User currentUser) {
        BaithakSession session = findByIdOrThrow(id);
        BaithakSchedule schedule = session.getSchedule();

        if (request.topic() != null)
            session.setTopic(request.topic());

        if (request.primaryNirupankarteId() != null) {
            Nirupankarte primary = validateNirupankarte(
                    request.primaryNirupankarteId(), schedule, request);
            session.setPrimaryNirupankarte(primary);
        }
        if (request.substituteNirupankarteId() != null) {
            Nirupankarte sub = validateNirupankarte(
                    request.substituteNirupankarteId(), schedule, request);
            session.setSubstituteNirupankarte(sub);
        }

        session.setUpdatedBy(currentUser.getUserId());
        session = sessionRepository.save(session);
        return toResponse(session);
    }

    /**
     * Mark attendance for a teacher on a session.
     */
    @Transactional
    public AttendanceResponse markAttendance(Integer sessionId, AttendanceRequest request, User currentUser) {
        BaithakSession session = findByIdOrThrow(sessionId);

        // Check duplicate attendance
        if (attendanceRepository.existsBySession_SessionIdAndNirupankarte_NirupankarteId(
                sessionId, request.nirupankarteId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Attendance already marked for this nirupankarte on this session");
        }

        Nirupankarte nirupankarte = nirupankarteRepository.findById(request.nirupankarteId())
                .orElseThrow(() -> new ResourceNotFoundException("Nirupankarte", "nirupankarteId",
                        request.nirupankarteId()));

        NirupankarteSessionAttendance attendance = new NirupankarteSessionAttendance();
        attendance.setSession(session);
        attendance.setNirupankarte(nirupankarte);
        attendance.setIsPresent(request.isPresent());
        attendance.setRoleType(request.roleType());
        attendance.setRemarks(request.remarks());
        attendance.setMarkedBy(currentUser.getUserId());
        attendance = attendanceRepository.save(attendance);

        log.info("Attendance marked: session={}, nirupankarte={}, present={} by {}",
                sessionId, request.nirupankarteId(), request.isPresent(), currentUser.getEmail());
        return toAttendanceResponse(attendance);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendance(Integer sessionId) {
        findByIdOrThrow(sessionId);
        return attendanceRepository.findBySession_SessionId(sessionId).stream()
                .map(SessionService::toAttendanceResponse).collect(Collectors.toList());
    }

    /**
     * Validate nirupankarte: exists, specialization matches type, no
     * double-booking.
     */
    private Nirupankarte validateNirupankarte(Integer nirupankarteId, BaithakSchedule schedule,
            SessionRequest request) {
        Nirupankarte n = nirupankarteRepository.findById(nirupankarteId)
                .orElseThrow(() -> new ResourceNotFoundException("Nirupankarte", "nirupankarteId", nirupankarteId));

        // Specialization check
        String typeName = schedule.getType().getTypeName().toLowerCase();
        Specialization spec = n.getSpecialization();
        if (spec != Specialization.both) {
            if (!spec.name().equalsIgnoreCase(typeName)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                        "Nirupankarte specialization '" + spec + "' does not match session type '" + typeName + "'");
            }
        }

        // Double-booking check
        long doubleBookings = sessionRepository.countDoubleBooking(
                nirupankarteId, request.sessionDate(), schedule.getStartTime(), schedule.getEndTime());
        if (doubleBookings > 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Nirupankarte is already assigned to another session at this time on " + request.sessionDate());
        }

        return n;
    }

    private BaithakSession findByIdOrThrow(Integer id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "sessionId", id));
    }

    public static SessionResponse toResponse(BaithakSession s) {
        BaithakSchedule sch = s.getSchedule();
        Nirupankarte primary = s.getPrimaryNirupankarte();
        Nirupankarte sub = s.getSubstituteNirupankarte();
        return new SessionResponse(
                s.getSessionId(),
                sch.getScheduleId(),
                sch.getBaithak().getBaithakName(),
                sch.getType().getTypeName(),
                s.getSessionDate(),
                s.getTopic(),
                s.getNotes(),
                s.getStatus(),
                primary != null ? primary.getNirupankarteId() : null,
                primary != null ? primary.getUser().getFirstName() + " " + primary.getUser().getLastName() : null,
                sub != null ? sub.getNirupankarteId() : null,
                sub != null ? sub.getUser().getFirstName() + " " + sub.getUser().getLastName() : null,
                s.getCreatedAt());
    }

    public static AttendanceResponse toAttendanceResponse(NirupankarteSessionAttendance a) {
        Nirupankarte n = a.getNirupankarte();
        return new AttendanceResponse(
                a.getAttendanceId(),
                a.getSession().getSessionId(),
                n.getNirupankarteId(),
                n.getUser().getFirstName() + " " + n.getUser().getLastName(),
                a.getIsPresent(),
                a.getRoleType(),
                a.getRemarks(),
                a.getMarkedAt());
    }
}
