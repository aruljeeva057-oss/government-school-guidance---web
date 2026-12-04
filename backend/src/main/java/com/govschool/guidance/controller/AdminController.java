package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.DashboardStats;
import com.govschool.guidance.dto.LoginRequest;
import com.govschool.guidance.dto.LoginResponse;
import com.govschool.guidance.service.AuthService;
import com.govschool.guidance.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class AdminController {
    private final AuthService auth;
    private final DashboardService dashboard;

    public AdminController(AuthService auth, DashboardService dashboard) {
        this.auth = auth; this.dashboard = dashboard;
    }

    @PostMapping("/api/admin/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest r) {
        return ApiResponse.ok("Login successful", auth.login(r));
    }

    @GetMapping("/api/admin/dashboard")
    public ApiResponse<DashboardStats> dashboard() { return ApiResponse.ok(dashboard.stats()); }
}
