package com.hr.datacenter.service;

import com.hr.datacenter.mapper.EmployeeMapper;
import com.hr.datacenter.mapper.WarningMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    private final EmployeeMapper employeeMapper;
    private final WarningMapper warningMapper;

    public AnalyticsService(EmployeeMapper employeeMapper, WarningMapper warningMapper) {
        this.employeeMapper = employeeMapper;
        this.warningMapper = warningMapper;
    }

    public Map<String, Object> dashboardOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        long onboard = employeeMapper.countOnboard();
        long hire = employeeMapper.countHireThisMonth();
        long leave = employeeMapper.countLeaveThisMonth();
        data.put("totalEmployees", onboard);
        data.put("onboardThisMonth", hire);
        data.put("leaveThisMonth", leave);
        data.put("turnoverRate", onboard == 0 ? 0 : Math.round((leave * 10000.0 / onboard)) / 10000.0);
        data.put("highRiskCount", warningMapper.countOpenHighRisk());
        return data;
    }

    public List<Map<String, Object>> orgEfficiency() {
        List<Map<String, Object>> rows = employeeMapper.deptEmployeeStats();
        for (Map<String, Object> row : rows) {
            Number count = (Number) row.get("employeeCount");
            double score = count == null ? 0 : Math.min(100.0, 60 + count.doubleValue() * 2);
            row.put("healthScore", Math.round(score * 100.0) / 100.0);
        }
        return rows;
    }

    public List<Map<String, Object>> talentPipeline() {
        return employeeMapper.talentPipelineStats();
    }

    public List<Map<String, Object>> salaryStructure() {
        return employeeMapper.salaryStructureStats();
    }

    public List<Map<String, Object>> warningSummary() {
        return warningMapper.warningSummary();
    }
}
