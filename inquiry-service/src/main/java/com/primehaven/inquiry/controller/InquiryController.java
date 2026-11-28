package com.primehaven.inquiry.controller;

import com.primehaven.inquiry.dto.InquiryReplyRequest;
import com.primehaven.inquiry.dto.InquiryRequest;
import com.primehaven.inquiry.dto.InquiryResponse;
import com.primehaven.inquiry.dto.InquiryStatusUpdateDto;
import com.primehaven.inquiry.model.InquiryStatus;
import com.primehaven.inquiry.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @PostMapping
    public ResponseEntity<?> createInquiry(@Valid @RequestBody InquiryRequest request) {
        try {
            InquiryResponse response = inquiryService.createInquiry(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<InquiryResponse>> getInquiries(
            @RequestParam(name = "propertyId", required = false) Long propertyId,
            @RequestParam(name = "clientId", required = false) Long clientId,
            @RequestParam(name = "agentId", required = false) Long agentId,
            @RequestParam(name = "status", required = false) InquiryStatus status) {
        List<InquiryResponse> list = inquiryService.searchInquiries(propertyId, clientId, agentId, status);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getInquiryById(@PathVariable("id") Long id) {
        try {
            InquiryResponse response = inquiryService.getInquiryById(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{id}/respond")
    public ResponseEntity<?> respondToInquiry(
            @PathVariable("id") Long id,
            @Valid @RequestBody InquiryReplyRequest replyRequest) {
        try {
            InquiryResponse response = inquiryService.respondToInquiry(id, replyRequest.getResponseMessage());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateInquiryStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody InquiryStatusUpdateDto statusUpdate) {
        try {
            InquiryResponse response = inquiryService.updateStatus(id, statusUpdate.getStatus());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{id}/schedule-visit")
    public ResponseEntity<?> scheduleVisitForInquiry(
            @PathVariable("id") Long id,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(name = "timeSlot", required = false) String timeSlot) {
        try {
            InquiryResponse response = inquiryService.scheduleVisitForInquiry(id, date, timeSlot);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<InquiryResponse>> getInquiriesByProperty(@PathVariable("propertyId") Long propertyId) {
        List<InquiryResponse> list = inquiryService.getInquiriesByProperty(propertyId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<InquiryResponse>> getInquiriesByClient(@PathVariable("clientId") Long clientId) {
        List<InquiryResponse> list = inquiryService.getInquiriesByClient(clientId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<InquiryResponse>> getInquiriesByAgent(@PathVariable("agentId") Long agentId) {
        List<InquiryResponse> list = inquiryService.getInquiriesByAgent(agentId);
        return ResponseEntity.ok(list);
    }
}
