package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class RuleSaveRequest {
    @NotBlank
    private String ruleCode;
    @NotBlank
    private String ruleName;
    @NotBlank
    private String ruleType;

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }
}
