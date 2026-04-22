package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.SyncService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/sync")
@CrossOrigin(origins = "*")
public class SyncController {
    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/trigger")
    public ApiResponse<Map<String, Object>> trigger() {
        return ApiResponse.success(syncService.trigger(SecurityUserUtil.currentUsername()));
    }

    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(syncService.page(pageNum, pageSize));
    }
}
