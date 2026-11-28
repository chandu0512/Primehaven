package com.primehaven.property.dto;

import com.primehaven.property.model.PropertyStatus;
import jakarta.validation.constraints.NotNull;

public class PropertyStatusUpdateDto {

    @NotNull(message = "Status cannot be null")
    private PropertyStatus status;

    public PropertyStatusUpdateDto() {
    }

    public PropertyStatusUpdateDto(PropertyStatus status) {
        this.status = status;
    }

    public PropertyStatus getStatus() {
        return status;
    }

    public void setStatus(PropertyStatus status) {
        this.status = status;
    }
}
