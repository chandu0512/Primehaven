package com.primehaven.visit.dto;

import com.primehaven.visit.model.VisitStatus;
import jakarta.validation.constraints.NotNull;

public class VisitStatusUpdateDto {

    @NotNull(message = "Status cannot be null")
    private VisitStatus status;

    private String feedback;

    public VisitStatusUpdateDto() {
    }

    public VisitStatusUpdateDto(VisitStatus status, String feedback) {
        this.status = status;
        this.feedback = feedback;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
