package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.service.OperationLogService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/system/log")
@CrossOrigin(origins = "*")
public class OperationLogController {
    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                             @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(operationLogService.page(pageNum, pageSize));
    }
}
