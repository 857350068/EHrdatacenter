package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class ReportTemplateSaveRequest {
    @NotBlank
    private String templateCode;
    @NotBlank
    private String templateName;
    @NotBlank
    private String reportType;

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }
}
