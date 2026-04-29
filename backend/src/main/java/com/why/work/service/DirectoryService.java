package com.why.work.service;

import com.why.work.entity.Department;
import com.why.work.entity.Doctor;
import com.why.work.entity.ScheduleSlot;
import com.why.work.entity.TimePeriod;
import com.why.work.exception.BusinessException;
import com.why.work.repository.DepartmentRepository;
import com.why.work.repository.DoctorRepository;
import com.why.work.repository.ScheduleSlotRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DirectoryService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final ScheduleSlotRepository scheduleSlotRepository;

    public DirectoryService(DepartmentRepository departmentRepository,
                            DoctorRepository doctorRepository,
                            ScheduleSlotRepository scheduleSlotRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.scheduleSlotRepository = scheduleSlotRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDepartments(String keyword) {
        return departmentRepository.search(normalizeKeyword(keyword)).stream()
                .map(this::toDepartmentMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDoctors(Long departmentId, String keyword) {
        return doctorRepository.search(departmentId, normalizeKeyword(keyword)).stream()
                .map(this::toDoctorMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSchedules(Long doctorId) {
        Doctor doctor = doctorRepository.findOneById(doctorId)
                .orElseThrow(() -> new BusinessException("医生不存在"));
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(7);
        List<Map<String, Object>> schedules = scheduleSlotRepository
                .findByDoctorIdAndScheduleDateBetweenOrderByScheduleDateAscTimePeriodAsc(doctorId, startDate, endDate)
                .stream()
                .map(this::toScheduleMap)
                .collect(Collectors.toList());

        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("doctor", toDoctorMap(doctor));
        map.put("schedules", schedules);
        return map;
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }

    private Map<String, Object> toDepartmentMap(Department department) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", department.getId());
        map.put("name", department.getName());
        map.put("description", department.getDescription());
        map.put("sortOrder", department.getSortOrder());
        map.put("doctorCount", doctorRepository.countByDepartmentId(department.getId()));
        return map;
    }

    private Map<String, Object> toDoctorMap(Doctor doctor) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", doctor.getId());
        map.put("name", doctor.getName());
        map.put("title", doctor.getTitle());
        map.put("specialty", doctor.getSpecialty());
        map.put("introduction", doctor.getIntroduction());
        map.put("departmentId", doctor.getDepartment().getId());
        map.put("departmentName", doctor.getDepartment().getName());
        return map;
    }

    private Map<String, Object> toScheduleMap(ScheduleSlot slot) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", slot.getId());
        map.put("scheduleDate", slot.getScheduleDate());
        map.put("timePeriod", slot.getTimePeriod());
        map.put("timePeriodLabel", slot.getTimePeriod() == TimePeriod.AM ? "上午" : "下午");
        map.put("totalCount", slot.getTotalCount());
        map.put("availableCount", slot.getAvailableCount());
        map.put("slotStatus", slot.getSlotStatus());
        return map;
    }
}
