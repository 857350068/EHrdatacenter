package com.hr.datacenter.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.datacenter.common.BizException;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.entity.Employee;
import com.hr.datacenter.mapper.ApprovalMapper;
import com.hr.datacenter.mapper.EmployeeMapper;
import com.hr.datacenter.mapper.OperationLogMapper;
import com.hr.datacenter.mapper.RuleMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApprovalService {
    private final ApprovalMapper approvalMapper;
    private final EmployeeMapper employeeMapper;
    private final RuleMapper ruleMapper;
    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    public ApprovalService(ApprovalMapper approvalMapper,
                           EmployeeMapper employeeMapper,
                           RuleMapper ruleMapper,
                           OperationLogMapper operationLogMapper,
                           ObjectMapper objectMapper) {
        this.approvalMapper = approvalMapper;
        this.employeeMapper = employeeMapper;
        this.ruleMapper = ruleMapper;
        this.operationLogMapper = operationLogMapper;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> submitRegularization(Long employeeId, String expectedDate, String note, String operator) {
        String contentJson = "{\"employeeId\":" + employeeId + ",\"expectedDate\":\"" + expectedDate + "\",\"note\":\"" + safe(note) + "\"}";
        approvalMapper.insertRequest("REGULARIZATION", employeeId, "EMP-" + employeeId, "员工转正审批", contentJson, 1L, 3L);
        operationLogMapper.insert("APPROVAL", "SUBMIT", operator, "提交转正审批 employeeId=" + employeeId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("businessType", "REGULARIZATION");
        data.put("employeeId", employeeId);
        data.put("status", "PENDING");
        return data;
    }

    public Map<String, Object> submitTransfer(Long employeeId, Long newDeptId, Long newPositionId, String effectiveDate, String reason, String operator) {
        String contentJson = "{\"employeeId\":" + employeeId + ",\"newDeptId\":" + newDeptId + ",\"newPositionId\":" + newPositionId + ",\"effectiveDate\":\"" + effectiveDate + "\",\"reason\":\"" + safe(reason) + "\"}";
        approvalMapper.insertRequest("TRANSFER", employeeId, "EMP-" + employeeId, "员工调岗审批", contentJson, 1L, 3L);
        operationLogMapper.insert("APPROVAL", "SUBMIT", operator, "提交调岗审批 employeeId=" + employeeId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("businessType", "TRANSFER");
        data.put("employeeId", employeeId);
        data.put("status", "PENDING");
        return data;
    }

    public Map<String, Object> submitRulePublish(Long ruleId,
                                                 String versionNo,
                                                 String fromVersion,
                                                 String configJson,
                                                 String changeNote,
                                                 String operator) {
        String contentJson = "{\"ruleId\":" + ruleId + ",\"versionNo\":\"" + versionNo + "\",\"fromVersion\":\"" + safe(fromVersion) + "\",\"configJson\":" + quote(configJson) + ",\"changeNote\":\"" + safe(changeNote) + "\"}";
        approvalMapper.insertRequest("RULE_PUBLISH", ruleId, "RULE-" + ruleId, "规则发布审批", contentJson, 1L, 1L);
        operationLogMapper.insert("APPROVAL", "SUBMIT", operator, "提交规则发布审批 ruleId=" + ruleId + ", version=" + versionNo);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("businessType", "RULE_PUBLISH");
        data.put("ruleId", ruleId);
        data.put("versionNo", versionNo);
        data.put("status", "PENDING");
        return data;
    }

    public PageResult<Map<String, Object>> page(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> records = approvalMapper.page(offset, pageSize);
        long total = approvalMapper.count();
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public Map<String, Object> decide(Long id, String action, String note, String operator) {
        Map<String, Object> request = approvalMapper.findById(id);
        if (request == null) {
            throw new BizException(40001, "审批单不存在");
        }
        String status = "APPROVED".equalsIgnoreCase(action) ? "APPROVED" : "REJECTED";
        approvalMapper.decide(id, status, 1L, note);
        approvalMapper.insertRecord(id, status, 1L, operator, note);
        if ("APPROVED".equals(status)) {
            applyBusiness(request, operator);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requestId", id);
        data.put("status", status);
        return data;
    }

    private void applyBusiness(Map<String, Object> request, String operator) {
        String businessType = String.valueOf(request.get("businessType"));
        Long businessId = ((Number) request.get("businessId")).longValue();
        String contentJson = String.valueOf(request.get("contentJson"));
        Map<String, Object> content = parseJson(contentJson);
        if ("REGULARIZATION".equals(businessType)) {
            Employee old = employeeMapper.findById(businessId);
            employeeMapper.regularize(businessId);
            Employee now = employeeMapper.findById(businessId);
            employeeMapper.insertChangeLog(businessId, "REGULARIZATION", toJson(old), toJson(now), "审批通过转正", 1L);
            operationLogMapper.insert("EMPLOYEE", "REGULARIZE", operator, "审批通过转正 employeeId=" + businessId);
            return;
        }
        if ("TRANSFER".equals(businessType)) {
            Employee old = employeeMapper.findById(businessId);
            Long newDeptId = ((Number) content.get("newDeptId")).longValue();
            Long newPositionId = ((Number) content.get("newPositionId")).longValue();
            employeeMapper.transfer(businessId, newDeptId, newPositionId);
            Employee now = employeeMapper.findById(businessId);
            employeeMapper.insertChangeLog(businessId, "TRANSFER", toJson(old), toJson(now), "审批通过调岗", 1L);
            operationLogMapper.insert("EMPLOYEE", "TRANSFER", operator, "审批通过调岗 employeeId=" + businessId);
            return;
        }
        if ("RULE_PUBLISH".equals(businessType)) {
            String versionNo = String.valueOf(content.get("versionNo"));
            String fromVersion = String.valueOf(content.get("fromVersion"));
            String configJson = String.valueOf(content.get("configJson"));
            String changeNote = String.valueOf(content.get("changeNote"));
            ruleMapper.deactivateRuleVersions(businessId);
            ruleMapper.activateRuleVersion(businessId, versionNo);
            ruleMapper.publish(businessId, versionNo, "ACTIVE");
            String diffJson = "{\"fromVersion\":\"" + safe(fromVersion) + "\",\"toVersion\":\"" + safe(versionNo) + "\",\"changeNote\":\"" + safe(changeNote) + "\",\"config\":\"" + safe(configJson) + "\"}";
            ruleMapper.insertVersionAudit(businessId, fromVersion, versionNo, diffJson, 1L);
            operationLogMapper.insert("RULE", "PUBLISH_APPROVED", operator, "审批通过规则发布 ruleId=" + businessId + ", version=" + versionNo);
        }
    }

    private Map<String, Object> parseJson(String contentJson) {
        try {
            return objectMapper.readValue(contentJson, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ex) {
            return new LinkedHashMap<>();
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return "{}";
        }
    }

    private String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\"", "\\\"");
    }

    private String quote(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "\"{}\"";
        }
        return "\"" + safe(json) + "\"";
    }
}
