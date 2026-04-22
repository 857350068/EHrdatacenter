package com.hr.datacenter.service;

import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.SyncTaskMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class SyncService {
    private final SyncTaskMapper syncTaskMapper;
    private final OperationLogMapper operationLogMapper;

    public SyncService(SyncTaskMapper syncTaskMapper, OperationLogMapper operationLogMapper) {
        this.syncTaskMapper = syncTaskMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public Map<String, Object> trigger(String operator) {
        String taskCode = "SYNC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        syncTaskMapper.insertTask(taskCode, "MySQL到Hive增量同步", "FCT", "hr_employee", "ods_hr_employee", "INCR", "SUCCESS");
        operationLogMapper.insert("SYNC", "TRIGGER", operator, "触发同步任务 " + taskCode);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("taskCode", taskCode);
        data.put("status", "SUCCESS");
        return data;
    }

    public Map<String, Object> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = syncTaskMapper.page(offset, pageSize);
        long total = syncTaskMapper.count();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("total", total);
        data.put("records", records);
        return data;
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void hourlySync() {
        String taskCode = "AUTO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        syncTaskMapper.insertTask(taskCode, "自动增量同步", "FCT", "hr_employee", "ods_hr_employee", "INCR", "SUCCESS");
    }
}
