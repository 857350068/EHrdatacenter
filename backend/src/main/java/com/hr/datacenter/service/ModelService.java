package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.mapper.ModelMapper;
import com.hr.datacenter.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ModelService {
    private final ModelMapper modelMapper;
    private final OperationLogMapper operationLogMapper;

    public ModelService(ModelMapper modelMapper, OperationLogMapper operationLogMapper) {
        this.modelMapper = modelMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public PageResult<Map<String, Object>> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = modelMapper.page(offset, pageSize);
        long total = modelMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public Map<String, Object> activate(String modelCode, String versionNo, String operator) {
        modelMapper.activate(modelCode, versionNo);
        operationLogMapper.insert("MODEL", "ACTIVATE", operator, "激活模型 " + modelCode + "@" + versionNo);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("modelCode", modelCode);
        data.put("versionNo", versionNo);
        data.put("status", "ACTIVE");
        return data;
    }
}
