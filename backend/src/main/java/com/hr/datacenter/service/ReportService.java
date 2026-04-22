package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.common.BizException;
import com.hr.datacenter.domain.entity.ReportInstance;
import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.ReportMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final ReportMapper reportMapper;
    private final OperationLogMapper operationLogMapper;

    public ReportService(ReportMapper reportMapper, OperationLogMapper operationLogMapper) {
        this.reportMapper = reportMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public ReportInstance generate(Long templateId, String periodStart, String periodEnd, String operator) {
        ReportInstance instance = new ReportInstance();
        instance.setTemplateId(templateId);
        instance.setPeriodStart(LocalDate.parse(periodStart));
        instance.setPeriodEnd(LocalDate.parse(periodEnd));
        instance.setReportName("报告-" + periodStart + "-" + periodEnd);
        instance.setStatus("SUCCESS");
        instance.setGeneratedAt(LocalDateTime.now());
        instance.setFileUrl("/download/report/" + System.currentTimeMillis() + ".xlsx");
        reportMapper.insert(instance);
        operationLogMapper.insert("REPORT", "GENERATE", operator, "生成报表 templateId=" + templateId);
        return instance;
    }

    public PageResult<ReportInstance> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<ReportInstance> records = reportMapper.page(offset, pageSize);
        long total = reportMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public Map<String, Object> export(Long reportId, String operator) {
        ReportInstance instance = reportMapper.findById(reportId);
        Map<String, Object> data = new LinkedHashMap<>();
        if (instance != null) {
            data.put("reportId", reportId);
            data.put("downloadUrl", instance.getFileUrl());
        } else {
            data.put("reportId", reportId);
            data.put("downloadUrl", "");
        }
        operationLogMapper.insert("REPORT", "EXPORT", operator, "导出报表 reportId=" + reportId);
        return data;
    }

    public ReportInstance retry(Long reportId, String reason, String operator) {
        ReportInstance instance = reportMapper.findById(reportId);
        if (instance == null) {
            throw new BizException(40001, "报表实例不存在");
        }
        String fileUrl = "/download/report/retry-" + reportId + "-" + System.currentTimeMillis() + ".xlsx";
        reportMapper.retrySuccess(reportId, fileUrl);
        operationLogMapper.insert("REPORT", "RETRY", operator, "重试报表 reportId=" + reportId + ", reason=" + reason);
        return reportMapper.findById(reportId);
    }
}
