package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.ReportGenerateRequest;
import com.hr.datacenter.domain.dto.ReportRetryRequest;
import com.hr.datacenter.domain.dto.ReportTemplateSaveRequest;
import com.hr.datacenter.domain.entity.ReportInstance;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.ReportService;
import com.hr.datacenter.service.ReportTemplateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/report")
@CrossOrigin(origins = "*")
public class ReportController {
    private final ReportService reportService;
    private final ReportTemplateService reportTemplateService;

    public ReportController(ReportService reportService, ReportTemplateService reportTemplateService) {
        this.reportService = reportService;
        this.reportTemplateService = reportTemplateService;
    }

    @PostMapping("/generate")
    public ApiResponse<ReportInstance> generate(@Validated @RequestBody ReportGenerateRequest request) {
        return ApiResponse.success(reportService.generate(
                request.getTemplateId(),
                request.getPeriodStart(),
                request.getPeriodEnd(),
                SecurityUserUtil.currentUsername()
        ));
    }

    @GetMapping("/instance/page")
    public ApiResponse<PageResult<ReportInstance>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                        @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(reportService.page(pageNum, pageSize));
    }

    @GetMapping("/template/page")
    public ApiResponse<PageResult<Map<String, Object>>> templatePage(@RequestParam(defaultValue = "1") int pageNum,
                                                                     @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(reportTemplateService.page(pageNum, pageSize));
    }

    @PostMapping("/template")
    public ApiResponse<Map<String, Object>> createTemplate(@Validated @RequestBody ReportTemplateSaveRequest request) {
        return ApiResponse.success(reportTemplateService.create(
                request.getTemplateCode(),
                request.getTemplateName(),
                request.getReportType(),
                SecurityUserUtil.currentUsername()
        ));
    }

    @GetMapping("/export/{id}")
    public ApiResponse<Map<String, Object>> export(@PathVariable Long id) {
        return ApiResponse.success(reportService.export(id, SecurityUserUtil.currentUsername()));
    }

    @PostMapping("/instance/{id}/retry")
    public ApiResponse<ReportInstance> retry(@PathVariable Long id, @RequestBody(required = false) ReportRetryRequest request) {
        String reason = request == null ? "" : request.getReason();
        return ApiResponse.success(reportService.retry(id, reason, SecurityUserUtil.currentUsername()));
    }
}
