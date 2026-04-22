package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.ModelActivateRequest;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.ModelService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/model")
@CrossOrigin(origins = "*")
public class ModelController {
    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                             @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(modelService.page(pageNum, pageSize));
    }

    @PostMapping("/activate")
    public ApiResponse<Map<String, Object>> activate(@Validated @RequestBody ModelActivateRequest request) {
        return ApiResponse.success(modelService.activate(request.getModelCode(), request.getVersionNo(), SecurityUserUtil.currentUsername()));
    }
}
