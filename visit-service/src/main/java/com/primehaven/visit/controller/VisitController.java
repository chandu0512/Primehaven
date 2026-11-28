package com.primehaven.visit.controller;

import com.primehaven.visit.dto.VisitRequest;
import com.primehaven.visit.dto.VisitResponse;
import com.primehaven.visit.dto.VisitStatusUpdateDto;
import com.primehaven.visit.model.VisitStatus;
import com.primehaven.visit.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final VisitService visitService;

    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping
    public ResponseEntity<?> scheduleVisit(@Valid @RequestBody VisitRequest request) {
        try {
            VisitResponse response = visitService.scheduleVisit(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<VisitResponse>> getVisits(
            @RequestParam(name = "propertyId", required = false) Long propertyId,
            @RequestParam(name = "clientId", required = false) Long clientId,
            @RequestParam(name = "agentId", required = false) Long agentId,
            @RequestParam(name = "status", required = false) VisitStatus status) {
        List<VisitResponse> list = visitService.searchVisits(propertyId, clientId, agentId, status);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVisitById(@PathVariable("id") Long id) {
        try {
            VisitResponse response = visitService.getVisitById(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateVisitStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody VisitStatusUpdateDto statusUpdate) {
        try {
            VisitResponse response = visitService.updateStatus(id, statusUpdate.getStatus(), statusUpdate.getFeedback());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelVisit(
            @PathVariable("id") Long id,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String reason = body != null ? body.get("reason") : "Cancelled by user";
            VisitResponse response = visitService.cancelVisit(id, reason);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<VisitResponse>> getVisitsByProperty(@PathVariable("propertyId") Long propertyId) {
        List<VisitResponse> list = visitService.getVisitsByProperty(propertyId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<VisitResponse>> getVisitsByClient(@PathVariable("clientId") Long clientId) {
        List<VisitResponse> list = visitService.getVisitsByClient(clientId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<VisitResponse>> getVisitsByAgent(@PathVariable("agentId") Long agentId) {
        List<VisitResponse> list = visitService.getVisitsByAgent(agentId);
        return ResponseEntity.ok(list);
    }
}
