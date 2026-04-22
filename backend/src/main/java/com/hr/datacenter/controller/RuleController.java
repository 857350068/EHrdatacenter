package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.RulePublishRequest;
import com.hr.datacenter.domain.dto.RuleSaveRequest;
import com.hr.datacenter.domain.entity.RuleItem;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.RuleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/rule")
@CrossOrigin(origins = "*")
public class RuleController {
    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<RuleItem>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(ruleService.page(pageNum, pageSize));
    }

    @PostMapping
    public ApiResponse<RuleItem> create(@Validated @RequestBody RuleSaveRequest request) {
        return ApiResponse.success(ruleService.create(request.getRuleCode(), request.getRuleName(), request.getRuleType(), SecurityUserUtil.currentUsername()));
    }

    @PostMapping("/publish")
    public ApiResponse<Map<String, Object>> publish(@Validated @RequestBody RulePublishRequest request) {
        return ApiResponse.success(ruleService.publish(
                request.getRuleId(),
                request.getVersionNo(),
                request.getConfigJson(),
                request.getChangeNote(),
                1L,
                SecurityUserUtil.currentUsername()
        ));
    }

    @GetMapping("/version/audit/page")
    public ApiResponse<PageResult<Map<String, Object>>> versionAuditPage(@RequestParam(defaultValue = "1") int pageNum,
                                                                         @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(ruleService.versionAuditPage(pageNum, pageSize));
    }
}
