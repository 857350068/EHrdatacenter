package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class OperationLogService {
    private final OperationLogMapper operationLogMapper;

    public OperationLogService(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    public PageResult<Map<String, Object>> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = operationLogMapper.page(offset, pageSize);
        long total = operationLogMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }
}
