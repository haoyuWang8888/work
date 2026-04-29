package com.why.work.controller;

import com.why.work.common.ApiResponse;
import com.why.work.service.DirectoryService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DirectoryController {

    private final DirectoryService directoryService;

    public DirectoryController(DirectoryService directoryService) {
        this.directoryService = directoryService;
    }

    @GetMapping("/api/departments")
    public ApiResponse<List<Map<String, Object>>> departments(@RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.success(directoryService.getDepartments(keyword));
    }

    @GetMapping("/api/doctors")
    public ApiResponse<List<Map<String, Object>>> doctors(@RequestParam(required = false) Long departmentId,
                                                          @RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.success(directoryService.getDoctors(departmentId, keyword));
    }

    @GetMapping("/api/schedules")
    public ApiResponse<Map<String, Object>> schedules(@RequestParam Long doctorId) {
        return ApiResponse.success(directoryService.getSchedules(doctorId));
    }
}
