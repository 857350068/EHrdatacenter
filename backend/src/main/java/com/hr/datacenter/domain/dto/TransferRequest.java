package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class TransferRequest {
    @NotNull
    private Long newDeptId;
    @NotNull
    private Long newPositionId;
    @NotBlank
    private String effectiveDate;
    private String reason;

    public Long getNewDeptId() {
        return newDeptId;
    }

    public void setNewDeptId(Long newDeptId) {
        this.newDeptId = newDeptId;
    }

    public Long getNewPositionId() {
        return newPositionId;
    }

    public void setNewPositionId(Long newPositionId) {
        this.newPositionId = newPositionId;
    }

    public String getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(String effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
