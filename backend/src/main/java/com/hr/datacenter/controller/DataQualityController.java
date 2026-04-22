package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.DataQualityService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/quality")
@CrossOrigin(origins = "*")
public class DataQualityController {
    private final DataQualityService dataQualityService;

    public DataQualityController(DataQualityService dataQualityService) {
        this.dataQualityService = dataQualityService;
    }

    @PostMapping("/task/run")
    public ApiResponse<Map<String, Object>> run() {
        return ApiResponse.success(dataQualityService.runOnce(SecurityUserUtil.currentUsername()));
    }

    @GetMapping("/task/page")
    public ApiResponse<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                             @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(dataQualityService.page(pageNum, pageSize));
    }
}
