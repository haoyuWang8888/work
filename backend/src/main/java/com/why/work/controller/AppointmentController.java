package com.why.work.controller;

import com.why.work.common.ApiResponse;
import com.why.work.dto.AppointmentCancelRequest;
import com.why.work.dto.AppointmentCreateRequest;
import com.why.work.service.AppointmentService;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listMine() {
        return ApiResponse.success(appointmentService.listMine());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@Valid @RequestBody AppointmentCreateRequest request) {
        return ApiResponse.success("预约成功", appointmentService.create(request));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Map<String, Object>> cancel(@PathVariable Long id,
                                                   @RequestBody(required = false) AppointmentCancelRequest request) {
        AppointmentCancelRequest payload = request == null ? new AppointmentCancelRequest() : request;
        return ApiResponse.success("预约已取消", appointmentService.cancel(id, payload));
    }
}
