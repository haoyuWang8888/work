package com.why.work.controller;

import com.why.work.common.ApiResponse;
import com.why.work.dto.ScheduleUpdateRequest;
import com.why.work.service.AdminService;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.success(adminService.dashboard());
    }

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> schedules(@RequestParam(required = false) Long doctorId) {
        return ApiResponse.success(adminService.listSchedules(doctorId));
    }

    @PutMapping("/schedules/{id}")
    public ApiResponse<Map<String, Object>> updateSchedule(@PathVariable Long id, @Valid @RequestBody ScheduleUpdateRequest request) {
        return ApiResponse.success("排班更新成功", adminService.updateSchedule(id, request));
    }

    @PostMapping("/appointments/{id}/complete")
    public ApiResponse<Map<String, Object>> complete(@PathVariable Long id) {
        return ApiResponse.success("预约已标记完成", adminService.completeAppointment(id));
    }
}
