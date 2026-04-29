package com.why.work.service;

import com.why.work.config.AuthContext;
import com.why.work.dto.PatientProfileRequest;
import com.why.work.entity.PatientProfile;
import com.why.work.entity.UserAccount;
import com.why.work.exception.BusinessException;
import com.why.work.repository.AppointmentRecordRepository;
import com.why.work.repository.PatientProfileRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientProfileService {

    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRecordRepository appointmentRecordRepository;

    public PatientProfileService(PatientProfileRepository patientProfileRepository,
                                 AppointmentRecordRepository appointmentRecordRepository) {
        this.patientProfileRepository = patientProfileRepository;
        this.appointmentRecordRepository = appointmentRecordRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMine() {
        Long userId = requireCurrentUser().getId();
        return patientProfileRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> create(PatientProfileRequest request) {
        if (patientProfileRepository.existsByIdCard(request.getIdCard().trim())) {
            throw new BusinessException("该身份证号已存在");
        }
        PatientProfile profile = new PatientProfile();
        profile.setUser(requireCurrentUser());
        apply(profile, request);
        patientProfileRepository.save(profile);
        return toMap(profile);
    }

    @Transactional
    public Map<String, Object> update(Long id, PatientProfileRequest request) {
        PatientProfile profile = patientProfileRepository.findByIdAndUserId(id, requireCurrentUser().getId())
                .orElseThrow(() -> new BusinessException("未找到该就诊人"));
        if (patientProfileRepository.existsByIdCardAndIdNot(request.getIdCard().trim(), id)) {
            throw new BusinessException("该身份证号已被其他就诊人使用");
        }
        apply(profile, request);
        patientProfileRepository.save(profile);
        return toMap(profile);
    }

    @Transactional
    public void delete(Long id) {
        PatientProfile profile = patientProfileRepository.findByIdAndUserId(id, requireCurrentUser().getId())
                .orElseThrow(() -> new BusinessException("未找到该就诊人"));
        if (appointmentRecordRepository.countByPatientProfileId(id) > 0) {
            throw new BusinessException("该就诊人已有预约记录，不能删除");
        }
        patientProfileRepository.delete(profile);
    }

    private void apply(PatientProfile profile, PatientProfileRequest request) {
        profile.setName(request.getName().trim());
        profile.setIdCard(request.getIdCard().trim().toUpperCase());
        profile.setPhone(request.getPhone().trim());
        profile.setRelationLabel(request.getRelationLabel().trim());
    }

    private Map<String, Object> toMap(PatientProfile profile) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", profile.getId());
        map.put("name", profile.getName());
        map.put("idCard", profile.getIdCard());
        map.put("phone", profile.getPhone());
        map.put("relationLabel", profile.getRelationLabel());
        map.put("createdAt", profile.getCreatedAt());
        return map;
    }

    private UserAccount requireCurrentUser() {
        UserAccount user = AuthContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }
}
