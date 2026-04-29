package com.why.work.service;

import com.why.work.config.AuthContext;
import com.why.work.dto.AppointmentCancelRequest;
import com.why.work.dto.AppointmentCreateRequest;
import com.why.work.entity.AppointmentRecord;
import com.why.work.entity.AppointmentStatus;
import com.why.work.entity.PatientProfile;
import com.why.work.entity.ScheduleSlot;
import com.why.work.entity.ScheduleStatus;
import com.why.work.entity.TimePeriod;
import com.why.work.entity.UserAccount;
import com.why.work.exception.BusinessException;
import com.why.work.repository.AppointmentRecordRepository;
import com.why.work.repository.PatientProfileRepository;
import com.why.work.repository.ScheduleSlotRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRecordRepository appointmentRecordRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final ScheduleSlotRepository scheduleSlotRepository;

    public AppointmentService(AppointmentRecordRepository appointmentRecordRepository,
                              PatientProfileRepository patientProfileRepository,
                              ScheduleSlotRepository scheduleSlotRepository) {
        this.appointmentRecordRepository = appointmentRecordRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.scheduleSlotRepository = scheduleSlotRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMine() {
        Long userId = requireCurrentUser().getId();
        return appointmentRecordRepository.findAllByUserId(userId).stream()
                .map(this::toAppointmentMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> create(AppointmentCreateRequest request) {
        UserAccount currentUser = requireCurrentUser();
        PatientProfile patientProfile = patientProfileRepository
                .findLockedByIdAndUserId(request.getPatientProfileId(), currentUser.getId())
                .orElseThrow(() -> new BusinessException("就诊人不存在"));
        ScheduleSlot slot = scheduleSlotRepository.findLockedWithDoctorById(request.getScheduleSlotId())
                .orElseThrow(() -> new BusinessException("排班不存在"));

        if (slot.getScheduleDate().isBefore(LocalDate.now())) {
            throw new BusinessException("该排班日期已过期");
        }
        if (slot.getScheduleDate().isAfter(LocalDate.now().plusDays(7))) {
            throw new BusinessException("仅支持预约未来 7 天内的号源");
        }
        if (slot.getSlotStatus() == ScheduleStatus.PAUSED) {
            throw new BusinessException("当前排班已停诊");
        }
        if (slot.getAvailableCount() <= 0 || slot.getSlotStatus() == ScheduleStatus.FULL) {
            throw new BusinessException("当前号源已约满");
        }

        Long departmentId = slot.getDoctor().getDepartment().getId();
        long duplicated = appointmentRecordRepository.countActiveSameDayAppointment(
                patientProfile.getId(),
                departmentId,
                slot.getScheduleDate()
        );
        if (duplicated > 0) {
            throw new BusinessException("同一就诊人同一科室同一天只能预约一次");
        }

        slot.setAvailableCount(slot.getAvailableCount() - 1);
        slot.setSlotStatus(slot.getAvailableCount() > 0 ? ScheduleStatus.AVAILABLE : ScheduleStatus.FULL);
        scheduleSlotRepository.save(slot);

        AppointmentRecord appointment = new AppointmentRecord();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setUser(currentUser);
        appointment.setPatientProfile(patientProfile);
        appointment.setDepartment(slot.getDoctor().getDepartment());
        appointment.setDoctor(slot.getDoctor());
        appointment.setScheduleSlot(slot);
        appointment.setVisitDate(slot.getScheduleDate());
        appointment.setTimePeriod(slot.getTimePeriod());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setNoticeSent(Boolean.TRUE);
        appointment.setActiveBooking(1);
        appointmentRecordRepository.save(appointment);
        return toAppointmentMap(appointment);
    }

    @Transactional
    public Map<String, Object> cancel(Long id, AppointmentCancelRequest request) {
        UserAccount currentUser = requireCurrentUser();
        AppointmentRecord appointment = appointmentRecordRepository.findLockedOwnedById(id, currentUser.getId())
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("当前预约状态不允许取消");
        }
        if (appointment.getCreatedAt().plusMinutes(30).isBefore(LocalDateTime.now())) {
            throw new BusinessException("预约超过 30 分钟，不可免费取消");
        }

        ScheduleSlot slot = scheduleSlotRepository.findLockedWithDoctorById(appointment.getScheduleSlot().getId())
                .orElseThrow(() -> new BusinessException("对应排班不存在"));
        if (slot.getAvailableCount() < slot.getTotalCount()) {
            slot.setAvailableCount(slot.getAvailableCount() + 1);
        }
        if (slot.getSlotStatus() != ScheduleStatus.PAUSED) {
            slot.setSlotStatus(slot.getAvailableCount() > 0 ? ScheduleStatus.AVAILABLE : ScheduleStatus.FULL);
        }
        scheduleSlotRepository.save(slot);

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setActiveBooking(null);
        appointment.setCancelReason(request.getReason() == null || request.getReason().trim().isEmpty()
                ? "用户主动取消"
                : request.getReason().trim());
        appointment.setCancelledAt(LocalDateTime.now());
        appointmentRecordRepository.save(appointment);
        return toAppointmentMap(appointment);
    }

    private String generateAppointmentNo() {
        return "GH" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    private Map<String, Object> toAppointmentMap(AppointmentRecord appointment) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", appointment.getId());
        map.put("appointmentNo", appointment.getAppointmentNo());
        map.put("status", appointment.getStatus());
        map.put("statusLabel", statusLabel(appointment.getStatus()));
        map.put("visitDate", appointment.getVisitDate());
        map.put("timePeriod", appointment.getTimePeriod());
        map.put("timePeriodLabel", appointment.getTimePeriod() == TimePeriod.AM ? "上午" : "下午");
        map.put("departmentName", appointment.getDepartment().getName());
        map.put("doctorName", appointment.getDoctor().getName());
        map.put("doctorTitle", appointment.getDoctor().getTitle());
        map.put("patientName", appointment.getPatientProfile().getName());
        map.put("noticeSent", appointment.getNoticeSent());
        map.put("canCancel", appointment.getStatus() == AppointmentStatus.PENDING
                && appointment.getCreatedAt().plusMinutes(30).isAfter(LocalDateTime.now()));
        map.put("cancelReason", appointment.getCancelReason());
        map.put("cancelledAt", appointment.getCancelledAt());
        map.put("createdAt", appointment.getCreatedAt());
        return map;
    }

    private String statusLabel(AppointmentStatus status) {
        switch (status) {
            case PENDING:
                return "待就诊";
            case CANCELLED:
                return "已取消";
            case COMPLETED:
                return "已完成";
            default:
                return status.name();
        }
    }

    private UserAccount requireCurrentUser() {
        UserAccount user = AuthContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }
}
