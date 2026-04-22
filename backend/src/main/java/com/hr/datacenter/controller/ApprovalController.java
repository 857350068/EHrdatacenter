package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.ApprovalDecisionRequest;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.ApprovalService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/approval")
@CrossOrigin(origins = "*")
public class ApprovalController {
    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/request/page")
    public ApiResponse<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                             @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(approvalService.page(pageNum, pageSize));
    }

    @PostMapping("/request/{id}/decide")
    public ApiResponse<Map<String, Object>> decide(@PathVariable Long id,
                                                   @Validated @RequestBody ApprovalDecisionRequest request) {
        return ApiResponse.success(approvalService.decide(id, request.getAction(), request.getNote(), SecurityUserUtil.currentUsername()));
    }
}
