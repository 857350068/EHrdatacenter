package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.entity.WarningRecord;
import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.WarningMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarningService {
    private final WarningMapper warningMapper;
    private final OperationLogMapper operationLogMapper;

    public WarningService(WarningMapper warningMapper, OperationLogMapper operationLogMapper) {
        this.warningMapper = warningMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public PageResult<WarningRecord> page(int pageNum, int pageSize, String riskLevel, String status) {
        int offset = (pageNum - 1) * pageSize;
        List<WarningRecord> records = warningMapper.page(offset, pageSize, riskLevel, status);
        long total = warningMapper.count(riskLevel, status);
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public void handle(Long id, String status, String operator) {
        warningMapper.updateStatus(id, status);
        operationLogMapper.insert("WARNING", "HANDLE", operator, "处理预警ID=" + id + ", status=" + status);
    }
}
