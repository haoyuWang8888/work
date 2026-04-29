package com.why.work.controller;

import com.why.work.common.ApiResponse;
import com.why.work.service.AuthService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class CurrentUserController {

    private final AuthService authService;

    public CurrentUserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> me() {
        return ApiResponse.success(authService.currentUser());
    }
}
