package com.primehaven.inquiry.dto;

import com.primehaven.inquiry.model.InquiryStatus;
import jakarta.validation.constraints.NotNull;

public class InquiryStatusUpdateDto {

    @NotNull(message = "Status cannot be null")
    private InquiryStatus status;

    public InquiryStatusUpdateDto() {
    }

    public InquiryStatusUpdateDto(InquiryStatus status) {
        this.status = status;
    }

    public InquiryStatus getStatus() {
        return status;
    }

    public void setStatus(InquiryStatus status) {
        this.status = status;
    }
}
