package com.hr.datacenter.domain.dto;

import javax.validation.constraints.NotBlank;

public class WarningHandleRequest {
    @NotBlank
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
