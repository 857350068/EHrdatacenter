package com.hr.datacenter.service;

import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.entity.RuleItem;
import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.RuleMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RuleService {
    private final RuleMapper ruleMapper;
    private final OperationLogMapper operationLogMapper;
    private final ApprovalService approvalService;

    public RuleService(RuleMapper ruleMapper, OperationLogMapper operationLogMapper, ApprovalService approvalService) {
        this.ruleMapper = ruleMapper;
        this.operationLogMapper = operationLogMapper;
        this.approvalService = approvalService;
    }

    public PageResult<RuleItem> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<RuleItem> records = ruleMapper.page(offset, pageSize);
        long total = ruleMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public RuleItem create(String ruleCode, String ruleName, String ruleType, String operator) {
        RuleItem item = new RuleItem();
        item.setRuleCode(ruleCode);
        item.setRuleName(ruleName);
        item.setRuleType(ruleType);
        ruleMapper.insert(item);
        operationLogMapper.insert("RULE", "CREATE", operator, "创建规则 " + ruleCode);
        return item;
    }

    public Map<String, Object> publish(Long ruleId, String versionNo, String configJson, String changeNote, Long operatorUserId, String operator) {
        String activeConfig = ruleMapper.findActiveConfigJson(ruleId);
        String fromVersion = ruleMapper.findCurrentVersion(ruleId);
        ruleMapper.insertVersion(ruleId,
                versionNo,
                configJson == null || configJson.trim().isEmpty() ? "{}" : configJson,
                0,
                operatorUserId,
                changeNote == null ? "" : changeNote);
        ruleMapper.publish(ruleId, versionNo, "PENDING_APPROVAL");
        operationLogMapper.insert("RULE", "PUBLISH_SUBMIT", operator, "提交规则发布审批 ID=" + ruleId + ", version=" + versionNo);
        return approvalService.submitRulePublish(ruleId, versionNo, fromVersion, activeConfig, changeNote, operator);
    }

    public PageResult<Map<String, Object>> versionAuditPage(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = ruleMapper.pageVersionAudit(offset, pageSize);
        long total = ruleMapper.countVersionAudit();
        return new PageResult<>(pageNum, pageSize, total, records);
    }
}
