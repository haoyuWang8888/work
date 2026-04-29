package com.why.work.controller;

import com.why.work.common.ApiResponse;
import com.why.work.dto.PatientProfileRequest;
import com.why.work.service.PatientProfileService;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient-profiles")
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    public PatientProfileController(PatientProfileService patientProfileService) {
        this.patientProfileService = patientProfileService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listMine() {
        return ApiResponse.success(patientProfileService.listMine());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@Valid @RequestBody PatientProfileRequest request) {
        return ApiResponse.success("就诊人创建成功", patientProfileService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable Long id, @Valid @RequestBody PatientProfileRequest request) {
        return ApiResponse.success("就诊人更新成功", patientProfileService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        patientProfileService.delete(id);
        return ApiResponse.success("就诊人删除成功", null);
    }
}
