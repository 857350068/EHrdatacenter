package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class RegularizationRequest {
    @NotBlank
    private String expectedDate;
    private String note;

    public String getExpectedDate() {
        return expectedDate;
    }

    public void setExpectedDate(String expectedDate) {
        this.expectedDate = expectedDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
