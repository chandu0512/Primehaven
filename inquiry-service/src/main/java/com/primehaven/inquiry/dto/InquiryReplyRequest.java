package com.primehaven.inquiry.dto;

import jakarta.validation.constraints.NotBlank;

public class InquiryReplyRequest {

    @NotBlank(message = "Response message is required")
    private String responseMessage;

    public InquiryReplyRequest() {
    }

    public InquiryReplyRequest(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
}
