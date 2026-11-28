package com.primehaven.inquiry.service;

import com.primehaven.inquiry.client.PropertyServiceClient;
import com.primehaven.inquiry.client.VisitServiceClient;
import com.primehaven.inquiry.dto.*;
import com.primehaven.inquiry.model.Inquiry;
import com.primehaven.inquiry.model.InquiryStatus;
import com.primehaven.inquiry.repository.InquiryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InquiryService {

    private static final Logger logger = LoggerFactory.getLogger(InquiryService.class);

    private final InquiryRepository inquiryRepository;
    private final PropertyServiceClient propertyServiceClient;
    private final VisitServiceClient visitServiceClient;

    public InquiryService(InquiryRepository inquiryRepository,
                          @Autowired(required = false) PropertyServiceClient propertyServiceClient,
                          @Autowired(required = false) VisitServiceClient visitServiceClient) {
        this.inquiryRepository = inquiryRepository;
        this.propertyServiceClient = propertyServiceClient;
        this.visitServiceClient = visitServiceClient;
    }

    @Transactional
    public InquiryResponse createInquiry(InquiryRequest request) {
        Inquiry inquiry = new Inquiry();
        inquiry.setPropertyId(request.getPropertyId());
        inquiry.setClientId(request.getClientId());
        inquiry.setClientName(request.getClientName());
        inquiry.setClientEmail(request.getClientEmail());
        inquiry.setClientPhone(request.getClientPhone());
        inquiry.setSubject(request.getSubject());
        inquiry.setMessage(request.getMessage());
        inquiry.setRequestSiteVisit(request.isRequestSiteVisit());
        inquiry.setPreferredVisitDate(request.getPreferredVisitDate());
        inquiry.setPreferredTimeSlot(request.getPreferredTimeSlot());
        inquiry.setStatus(InquiryStatus.NEW);

        // Step 1: Inter-service communication (Inquiry -> Property Service)
        if (propertyServiceClient != null) {
            try {
                PropertyDto property = propertyServiceClient.getPropertyById(request.getPropertyId(), false);
                if (property != null) {
                    inquiry.setPropertyTitle(property.getTitle());
                    inquiry.setAgentId(property.getAgentId());
                    inquiry.setAgentName(property.getAgentName());

                    // Increment inquiry count on property
                    try {
                        propertyServiceClient.incrementInquiryCount(request.getPropertyId());
                    } catch (Exception ex) {
                        logger.warn("Could not increment inquiry count on property {}: {}", request.getPropertyId(), ex.getMessage());
                    }
                }
            } catch (Exception e) {
                logger.warn("Could not fetch property details from PropertyService for ID {}: {}",
                        request.getPropertyId(), e.getMessage());
                inquiry.setPropertyTitle("Property #" + request.getPropertyId());
            }
        }

        // Step 2: Inter-service communication (Inquiry -> Visit Service)
        if (request.isRequestSiteVisit() && request.getPreferredVisitDate() != null && visitServiceClient != null) {
            try {
                String slot = request.getPreferredTimeSlot() != null ? request.getPreferredTimeSlot() : "10:00 AM - 11:00 AM";
                VisitRequestDto visitRequest = new VisitRequestDto(
                        request.getPropertyId(),
                        request.getClientId(),
                        request.getClientName(),
                        request.getClientEmail(),
                        request.getClientPhone(),
                        request.getPreferredVisitDate(),
                        slot,
                        "Generated from Customer Inquiry: " + request.getSubject()
                );
                VisitResponseDto bookedVisit = visitServiceClient.scheduleVisit(visitRequest);
                if (bookedVisit != null && bookedVisit.getId() != null) {
                    inquiry.setScheduledVisitId(bookedVisit.getId());
                    inquiry.setStatus(InquiryStatus.IN_PROGRESS);
                    logger.info("Successfully scheduled inspection visit #{} for inquiry", bookedVisit.getId());
                }
            } catch (Exception e) {
                logger.warn("Could not schedule visit via VisitService: {}", e.getMessage());
            }
        }

        Inquiry saved = inquiryRepository.save(inquiry);
        return mapToResponse(saved);
    }

    @Transactional
    public InquiryResponse scheduleVisitForInquiry(Long inquiryId, LocalDate date, String timeSlot) {
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new IllegalArgumentException("Inquiry not found with id: " + inquiryId));

        if (visitServiceClient != null) {
            String slot = timeSlot != null ? timeSlot : "10:00 AM - 11:00 AM";
            LocalDate visitDate = date != null ? date : LocalDate.now().plusDays(1);
            VisitRequestDto visitRequest = new VisitRequestDto(
                    inquiry.getPropertyId(),
                    inquiry.getClientId(),
                    inquiry.getClientName(),
                    inquiry.getClientEmail(),
                    inquiry.getClientPhone(),
                    visitDate,
                    slot,
                    "Follow-up visit for inquiry: " + inquiry.getSubject()
            );
            VisitResponseDto bookedVisit = visitServiceClient.scheduleVisit(visitRequest);
            if (bookedVisit != null) {
                inquiry.setScheduledVisitId(bookedVisit.getId());
                inquiry.setRequestSiteVisit(true);
                inquiry.setPreferredVisitDate(visitDate);
                inquiry.setPreferredTimeSlot(slot);
                inquiry.setStatus(InquiryStatus.IN_PROGRESS);
            }
        }

        Inquiry updated = inquiryRepository.save(inquiry);
        return mapToResponse(updated);
    }

    @Transactional
    public InquiryResponse respondToInquiry(Long inquiryId, String responseMessage) {
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new IllegalArgumentException("Inquiry not found with id: " + inquiryId));

        inquiry.setAgentResponse(responseMessage);
        inquiry.setStatus(InquiryStatus.RESOLVED);
        Inquiry updated = inquiryRepository.save(inquiry);
        return mapToResponse(updated);
    }

    @Transactional
    public InquiryResponse updateStatus(Long inquiryId, InquiryStatus status) {
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new IllegalArgumentException("Inquiry not found with id: " + inquiryId));

        inquiry.setStatus(status);
        Inquiry updated = inquiryRepository.save(inquiry);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public InquiryResponse getInquiryById(Long id) {
        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inquiry not found with id: " + id));
        return mapToResponse(inquiry);
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> searchInquiries(Long propertyId, Long clientId, Long agentId, InquiryStatus status) {
        return inquiryRepository.searchInquiries(propertyId, clientId, agentId, status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> getInquiriesByProperty(Long propertyId) {
        return inquiryRepository.findByPropertyId(propertyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> getInquiriesByClient(Long clientId) {
        return inquiryRepository.findByClientId(clientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> getInquiriesByAgent(Long agentId) {
        return inquiryRepository.findByAgentId(agentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private InquiryResponse mapToResponse(Inquiry i) {
        InquiryResponse resp = new InquiryResponse();
        resp.setId(i.getId());
        resp.setPropertyId(i.getPropertyId());
        resp.setPropertyTitle(i.getPropertyTitle());
        resp.setClientId(i.getClientId());
        resp.setClientName(i.getClientName());
        resp.setClientEmail(i.getClientEmail());
        resp.setClientPhone(i.getClientPhone());
        resp.setAgentId(i.getAgentId());
        resp.setAgentName(i.getAgentName());
        resp.setSubject(i.getSubject());
        resp.setMessage(i.getMessage());
        resp.setRequestSiteVisit(i.isRequestSiteVisit());
        resp.setPreferredVisitDate(i.getPreferredVisitDate());
        resp.setPreferredTimeSlot(i.getPreferredTimeSlot());
        resp.setScheduledVisitId(i.getScheduledVisitId());
        resp.setStatus(i.getStatus());
        resp.setAgentResponse(i.getAgentResponse());
        resp.setCreatedAt(i.getCreatedAt());
        resp.setUpdatedAt(i.getUpdatedAt());
        return resp;
    }
}
