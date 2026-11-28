package com.primehaven.property.dto;

import java.time.LocalDate;

public class VisitSummaryDto {

    private Long id;
    private Long propertyId;
    private Long clientId;
    private String clientName;
    private LocalDate scheduledDate;
    private String timeSlot;
    private String status;

    public VisitSummaryDto() {
    }

    public VisitSummaryDto(Long id, Long propertyId, Long clientId, String clientName, LocalDate scheduledDate, String timeSlot, String status) {
        this.id = id;
        this.propertyId = propertyId;
        this.clientId = clientId;
        this.clientName = clientName;
        this.scheduledDate = scheduledDate;
        this.timeSlot = timeSlot;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
