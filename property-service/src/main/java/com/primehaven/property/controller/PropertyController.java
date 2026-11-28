package com.primehaven.property.controller;

import com.primehaven.property.dto.PropertyRequest;
import com.primehaven.property.dto.PropertyResponse;
import com.primehaven.property.dto.PropertyStatusUpdateDto;
import com.primehaven.property.model.PropertyStatus;
import com.primehaven.property.model.PropertyType;
import com.primehaven.property.service.PropertyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    public ResponseEntity<?> createProperty(@Valid @RequestBody PropertyRequest request) {
        try {
            PropertyResponse response = propertyService.createProperty(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getProperties(
            @RequestParam(name = "status", required = false) PropertyStatus status,
            @RequestParam(name = "city", required = false) String city,
            @RequestParam(name = "type", required = false) PropertyType type,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {
        List<PropertyResponse> properties = propertyService.searchProperties(status, city, type, minPrice, maxPrice);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPropertyById(
            @PathVariable("id") Long id,
            @RequestParam(name = "includeVisits", defaultValue = "true") boolean includeVisits) {
        try {
            PropertyResponse response = propertyService.getPropertyById(id, includeVisits);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProperty(@PathVariable("id") Long id, @Valid @RequestBody PropertyRequest request) {
        try {
            PropertyResponse response = propertyService.updateProperty(id, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updatePropertyStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody PropertyStatusUpdateDto statusUpdate) {
        try {
            PropertyResponse response = propertyService.updateStatus(id, statusUpdate.getStatus());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(@PathVariable("id") Long id) {
        try {
            propertyService.deleteProperty(id);
            Map<String, String> msg = new HashMap<>();
            msg.put("message", "Property deleted successfully");
            return ResponseEntity.ok(msg);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{id}/increment-inquiry")
    public ResponseEntity<?> incrementInquiry(@PathVariable("id") Long id) {
        try {
            PropertyResponse response = propertyService.incrementInquiryCount(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/increment-visit")
    public ResponseEntity<?> incrementVisit(@PathVariable("id") Long id) {
        try {
            PropertyResponse response = propertyService.incrementVisitCount(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<PropertyResponse>> getPropertiesByAgent(@PathVariable("agentId") Long agentId) {
        List<PropertyResponse> properties = propertyService.getPropertiesByAgent(agentId);
        return ResponseEntity.ok(properties);
    }
}
