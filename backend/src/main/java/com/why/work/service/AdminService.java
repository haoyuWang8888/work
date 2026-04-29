package com.why.work.service;

import com.why.work.config.AuthContext;
import com.why.work.dto.ScheduleUpdateRequest;
import com.why.work.entity.AppointmentRecord;
import com.why.work.entity.AppointmentStatus;
import com.why.work.entity.ScheduleSlot;
import com.why.work.entity.ScheduleStatus;
import com.why.work.entity.TimePeriod;
import com.why.work.entity.UserAccount;
import com.why.work.entity.UserRole;
import com.why.work.exception.BusinessException;
import com.why.work.repository.AppointmentRecordRepository;
import com.why.work.repository.DepartmentRepository;
import com.why.work.repository.DoctorRepository;
import com.why.work.repository.ScheduleSlotRepository;
import com.why.work.repository.UserAccountRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final ScheduleSlotRepository scheduleSlotRepository;
    private final AppointmentRecordRepository appointmentRecordRepository;
    private final UserAccountRepository userAccountRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    public AdminService(ScheduleSlotRepository scheduleSlotRepository,
                        AppointmentRecordRepository appointmentRecordRepository,
                        UserAccountRepository userAccountRepository,
                        DepartmentRepository departmentRepository,
                        DoctorRepository doctorRepository) {
        this.scheduleSlotRepository = scheduleSlotRepository;
        this.appointmentRecordRepository = appointmentRecordRepository;
        this.userAccountRepository = userAccountRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {
        requireAdmin();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("todayPendingAppointments", appointmentRecordRepository.countByVisitDateAndStatus(LocalDate.now(), AppointmentStatus.PENDING));
        map.put("totalPatients", userAccountRepository.count());
        map.put("departmentCount", departmentRepository.count());
        map.put("doctorCount", doctorRepository.count());
        map.put("hotDepartments", appointmentRecordRepository.findHotDepartments().stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<String, Object>();
                    item.put("departmentName", row[0]);
                    item.put("appointmentCount", row[1]);
                    return item;
                })
                .collect(Collectors.toList()));

        List<Object[]> dailyVolumeRows = appointmentRecordRepository.findRecentDailyVolume();
        List<Map<String, Object>> dailyVolume = new ArrayList<Map<String, Object>>();
        for (int i = dailyVolumeRows.size() - 1; i >= 0; i--) {
            Object[] row = dailyVolumeRows.get(i);
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("visitDay", row[0]);
            item.put("appointmentCount", row[1]);
            dailyVolume.add(item);
        }
        map.put("dailyVolume", dailyVolume);
        return map;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listSchedules(Long doctorId) {
        requireAdmin();
        return scheduleSlotRepository.searchForAdmin(doctorId).stream()
                .map(this::toScheduleMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> updateSchedule(Long id, ScheduleUpdateRequest request) {
        requireAdmin();
        ScheduleSlot slot = scheduleSlotRepository.findLockedWithDoctorById(id)
                .orElseThrow(() -> new BusinessException("排班不存在"));
        ScheduleStatus targetStatus = parseStatus(request.getSlotStatus());
        int bookedCount = slot.getTotalCount() - slot.getAvailableCount();
        if (request.getTotalCount() < bookedCount) {
            throw new BusinessException("新的号源总数不能小于已预约数量");
        }

        slot.setTotalCount(request.getTotalCount());
        slot.setAvailableCount(request.getTotalCount() - bookedCount);
        if (targetStatus == ScheduleStatus.PAUSED) {
            slot.setSlotStatus(ScheduleStatus.PAUSED);
        } else {
            slot.setSlotStatus(slot.getAvailableCount() > 0 ? ScheduleStatus.AVAILABLE : ScheduleStatus.FULL);
        }
        scheduleSlotRepository.save(slot);
        return toScheduleMap(slot);
    }

    @Transactional
    public Map<String, Object> completeAppointment(Long id) {
        requireAdmin();
        AppointmentRecord appointment = appointmentRecordRepository.findLockedById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setActiveBooking(null);
        appointmentRecordRepository.save(appointment);

        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", appointment.getId());
        map.put("status", appointment.getStatus());
        return map;
    }

    private ScheduleStatus parseStatus(String rawStatus) {
        try {
            return ScheduleStatus.valueOf(rawStatus.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new BusinessException("排班状态仅支持 AVAILABLE、FULL、PAUSED");
        }
    }

    private Map<String, Object> toScheduleMap(ScheduleSlot slot) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", slot.getId());
        map.put("doctorId", slot.getDoctor().getId());
        map.put("doctorName", slot.getDoctor().getName());
        map.put("departmentName", slot.getDoctor().getDepartment().getName());
        map.put("scheduleDate", slot.getScheduleDate());
        map.put("timePeriod", slot.getTimePeriod());
        map.put("timePeriodLabel", slot.getTimePeriod() == TimePeriod.AM ? "上午" : "下午");
        map.put("totalCount", slot.getTotalCount());
        map.put("availableCount", slot.getAvailableCount());
        map.put("slotStatus", slot.getSlotStatus());
        return map;
    }

    private UserAccount requireAdmin() {
        UserAccount user = AuthContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "仅管理员可执行此操作");
        }
        return user;
    }
}
