package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system")
@CrossOrigin(origins = "*")
public class SystemController {
    @Value("${project.runtime.mode-name}")
    private String modeName;
    @Value("${project.runtime.mode-desc}")
    private String modeDesc;

    @GetMapping("/runtime/profile")
    public ApiResponse<Map<String, Object>> runtimeProfile() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("modeName", modeName);
        data.put("modeDesc", modeDesc);
        data.put("dataSourceMode", "MYSQL_HIVE");
        data.put("dataSyncEnabled", true);
        return ApiResponse.success(data);
    }

    @GetMapping("/dict/all")
    public ApiResponse<Map<String, Object>> dictAll() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<Map<String, String>> employmentStatus = Arrays.asList(
                dict("ONBOARD", "在职"),
                dict("PROBATION", "试用"),
                dict("LEAVE", "离职")
        );
        List<Map<String, String>> riskLevel = Arrays.asList(
                dict("HIGH", "高"),
                dict("MIDDLE", "中"),
                dict("LOW", "低")
        );
        data.put("employmentStatus", employmentStatus);
        data.put("riskLevel", riskLevel);
        return ApiResponse.success(data);
    }

    private Map<String, String> dict(String value, String label) {
        Map<String, String> item = new LinkedHashMap<>();
        item.put("value", value);
        item.put("label", label);
        return item;
    }
}
