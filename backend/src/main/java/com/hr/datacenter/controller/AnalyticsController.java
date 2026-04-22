package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(analyticsService.dashboardOverview());
    }

    @GetMapping("/org-efficiency")
    public ApiResponse<List<Map<String, Object>>> orgEfficiency() {
        return ApiResponse.success(analyticsService.orgEfficiency());
    }

    @GetMapping("/talent-pipeline")
    public ApiResponse<List<Map<String, Object>>> talentPipeline() {
        return ApiResponse.success(analyticsService.talentPipeline());
    }

    @GetMapping("/salary-structure")
    public ApiResponse<List<Map<String, Object>>> salaryStructure() {
        return ApiResponse.success(analyticsService.salaryStructure());
    }

    @GetMapping("/warning")
    public ApiResponse<List<Map<String, Object>>> warning() {
        return ApiResponse.success(analyticsService.warningSummary());
    }
}
