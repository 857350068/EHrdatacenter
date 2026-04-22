package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.ReportTemplateMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportTemplateService {
    private final ReportTemplateMapper reportTemplateMapper;
    private final OperationLogMapper operationLogMapper;

    public ReportTemplateService(ReportTemplateMapper reportTemplateMapper, OperationLogMapper operationLogMapper) {
        this.reportTemplateMapper = reportTemplateMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public PageResult<Map<String, Object>> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = reportTemplateMapper.page(offset, pageSize);
        long total = reportTemplateMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public Map<String, Object> create(String templateCode, String templateName, String reportType, String operator) {
        reportTemplateMapper.insert(templateCode, templateName, reportType);
        operationLogMapper.insert("REPORT_TEMPLATE", "CREATE", operator, "创建报表模板 " + templateCode);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("templateCode", templateCode);
        data.put("templateName", templateName);
        data.put("reportType", reportType);
        return data;
    }
}
