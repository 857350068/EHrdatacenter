package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotNull;

public class ReportGenerateRequest {
    @NotNull
    private Long templateId;
    @NotNull
    private String periodStart;
    @NotNull
    private String periodEnd;

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(String periodStart) {
        this.periodStart = periodStart;
    }

    public String getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(String periodEnd) {
        this.periodEnd = periodEnd;
    }
}
