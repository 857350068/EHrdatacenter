package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.WarningHandleRequest;
import com.hr.datacenter.domain.entity.WarningRecord;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.WarningService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/warning")
@CrossOrigin(origins = "*")
public class WarningController {
    private final WarningService warningService;

    public WarningController(WarningService warningService) {
        this.warningService = warningService;
    }

    @GetMapping("/list")
    public ApiResponse<PageResult<WarningRecord>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize,
                                                       @RequestParam(required = false) String riskLevel,
                                                       @RequestParam(required = false) String status) {
        return ApiResponse.success(warningService.page(pageNum, pageSize, riskLevel, status));
    }

    @PostMapping("/{id}/handle")
    public ApiResponse<Object> handle(@PathVariable Long id, @Validated @RequestBody WarningHandleRequest request) {
        warningService.handle(id, request.getStatus(), SecurityUserUtil.currentUsername());
        return ApiResponse.success(null);
    }
}
