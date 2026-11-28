package com.primehaven.visit.service;

import com.primehaven.visit.client.PropertyServiceClient;
import com.primehaven.visit.dto.PropertyDto;
import com.primehaven.visit.dto.VisitRequest;
import com.primehaven.visit.dto.VisitResponse;
import com.primehaven.visit.model.Visit;
import com.primehaven.visit.model.VisitStatus;
import com.primehaven.visit.repository.VisitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VisitService {

    private static final Logger logger = LoggerFactory.getLogger(VisitService.class);

    private final VisitRepository visitRepository;
    private final PropertyServiceClient propertyServiceClient;

    public VisitService(VisitRepository visitRepository,
                        @Autowired(required = false) PropertyServiceClient propertyServiceClient) {
        this.visitRepository = visitRepository;
        this.propertyServiceClient = propertyServiceClient;
    }

    @Transactional
    public VisitResponse scheduleVisit(VisitRequest request) {
        Visit visit = new Visit();
        visit.setPropertyId(request.getPropertyId());
        visit.setClientId(request.getClientId());
        visit.setClientName(request.getClientName());
        visit.setClientEmail(request.getClientEmail());
        visit.setClientPhone(request.getClientPhone());
        visit.setScheduledDate(request.getScheduledDate());
        visit.setTimeSlot(request.getTimeSlot());
        visit.setNotes(request.getNotes());
        visit.setStatus(VisitStatus.SCHEDULED);

        // Inter-service call to Property Service to fetch property and agent metadata
        if (propertyServiceClient != null) {
            try {
                PropertyDto property = propertyServiceClient.getPropertyById(request.getPropertyId(), false);
                if (property != null) {
                    visit.setPropertyTitle(property.getTitle());
                    visit.setPropertyAddress(property.getAddress() + ", " + property.getCity());
                    visit.setAgentId(property.getAgentId());
                    visit.setAgentName(property.getAgentName());

                    // Increment property visit counter via inter-service call
                    try {
                        propertyServiceClient.incrementVisitCount(request.getPropertyId());
                    } catch (Exception ex) {
                        logger.warn("Could not increment visit count on property {}: {}", request.getPropertyId(), ex.getMessage());
                    }
                }
            } catch (Exception e) {
                logger.warn("Could not retrieve property details from PropertyService for property {}: {}",
                        request.getPropertyId(), e.getMessage());
                visit.setPropertyTitle("Property #" + request.getPropertyId());
            }
        }

        Visit saved = visitRepository.save(visit);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public VisitResponse getVisitById(Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Visit not found with id: " + id));
        return mapToResponse(visit);
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> searchVisits(Long propertyId, Long clientId, Long agentId, VisitStatus status) {
        List<Visit> list = visitRepository.searchVisits(propertyId, clientId, agentId, status);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> getVisitsByProperty(Long propertyId) {
        return visitRepository.findByPropertyId(propertyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> getVisitsByClient(Long clientId) {
        return visitRepository.findByClientId(clientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> getVisitsByAgent(Long agentId) {
        return visitRepository.findByAgentId(agentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VisitResponse updateStatus(Long id, VisitStatus newStatus, String feedback) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Visit not found with id: " + id));

        visit.setStatus(newStatus);
        if (feedback != null && !feedback.isBlank()) {
            visit.setFeedback(feedback);
        }
        Visit updated = visitRepository.save(visit);
        return mapToResponse(updated);
    }

    @Transactional
    public VisitResponse cancelVisit(Long id, String reason) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Visit not found with id: " + id));

        visit.setStatus(VisitStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            String currentNotes = visit.getNotes() != null ? visit.getNotes() + " | Cancellation Reason: " + reason : "Cancellation Reason: " + reason;
            visit.setNotes(currentNotes);
        }
        Visit updated = visitRepository.save(visit);
        return mapToResponse(updated);
    }

    private VisitResponse mapToResponse(Visit v) {
        VisitResponse resp = new VisitResponse();
        resp.setId(v.getId());
        resp.setPropertyId(v.getPropertyId());
        resp.setPropertyTitle(v.getPropertyTitle());
        resp.setPropertyAddress(v.getPropertyAddress());
        resp.setClientId(v.getClientId());
        resp.setClientName(v.getClientName());
        resp.setClientEmail(v.getClientEmail());
        resp.setClientPhone(v.getClientPhone());
        resp.setAgentId(v.getAgentId());
        resp.setAgentName(v.getAgentName());
        resp.setScheduledDate(v.getScheduledDate());
        resp.setTimeSlot(v.getTimeSlot());
        resp.setStatus(v.getStatus());
        resp.setNotes(v.getNotes());
        resp.setFeedback(v.getFeedback());
        resp.setCreatedAt(v.getCreatedAt());
        resp.setUpdatedAt(v.getUpdatedAt());
        return resp;
    }
}
