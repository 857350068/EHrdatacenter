package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class ApprovalDecisionRequest {
    @NotBlank
    private String action;
    private String note;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
