package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class ModelActivateRequest {
    @NotBlank
    private String modelCode;
    @NotBlank
    private String versionNo;

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public String getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(String versionNo) {
        this.versionNo = versionNo;
    }
}
