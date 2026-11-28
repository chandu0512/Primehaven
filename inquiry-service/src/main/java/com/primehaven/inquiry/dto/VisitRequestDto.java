package com.primehaven.inquiry.dto;

import java.time.LocalDate;

public class VisitRequestDto {

    private Long propertyId;
    private Long clientId;
    private String clientName;
    private String clientEmail;
    private String clientPhone;
    private LocalDate scheduledDate;
    private String timeSlot;
    private String notes;

    public VisitRequestDto() {
    }

    public VisitRequestDto(Long propertyId, Long clientId, String clientName, String clientEmail,
                           String clientPhone, LocalDate scheduledDate, String timeSlot, String notes) {
        this.propertyId = propertyId;
        this.clientId = clientId;
        this.clientName = clientName;
        this.clientEmail = clientEmail;
        this.clientPhone = clientPhone;
        this.scheduledDate = scheduledDate;
        this.timeSlot = timeSlot;
        this.notes = notes;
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

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public String getClientPhone() {
        return clientPhone;
    }

    public void setClientPhone(String clientPhone) {
        this.clientPhone = clientPhone;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
