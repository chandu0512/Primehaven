package com.primehaven.inquiry.service;

import com.primehaven.inquiry.client.PropertyServiceClient;
import com.primehaven.inquiry.client.VisitServiceClient;
import com.primehaven.inquiry.dto.*;
import com.primehaven.inquiry.model.Inquiry;
import com.primehaven.inquiry.model.InquiryStatus;
import com.primehaven.inquiry.repository.InquiryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InquiryServiceTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private PropertyServiceClient propertyServiceClient;

    @Mock
    private VisitServiceClient visitServiceClient;

    @InjectMocks
    private InquiryService inquiryService;

    private Inquiry sampleInquiry;

    @BeforeEach
    void setUp() {
        sampleInquiry = new Inquiry();
        sampleInquiry.setId(200L);
        sampleInquiry.setPropertyId(1L);
        sampleInquiry.setPropertyTitle("Waterfront Villa");
        sampleInquiry.setClientId(3L);
        sampleInquiry.setClientName("John Doe");
        sampleInquiry.setClientEmail("john@example.com");
        sampleInquiry.setSubject("Pricing negotiation inquiry");
        sampleInquiry.setMessage("Is the seller open to offers?");
        sampleInquiry.setStatus(InquiryStatus.NEW);
    }

    @Test
    void testCreateInquiryWithInterServicePropertyAndVisit() {
        InquiryRequest req = new InquiryRequest();
        req.setPropertyId(1L);
        req.setClientId(3L);
        req.setClientName("John Doe");
        req.setClientEmail("john@example.com");
        req.setSubject("Pricing negotiation inquiry");
        req.setMessage("Is the seller open to offers?");
        req.setRequestSiteVisit(true);
        req.setPreferredVisitDate(LocalDate.now().plusDays(3));
        req.setPreferredTimeSlot("02:00 PM - 03:00 PM");

        PropertyDto mockProp = new PropertyDto();
        mockProp.setId(1L);
        mockProp.setTitle("Waterfront Villa");
        mockProp.setAgentId(2L);
        mockProp.setAgentName("Sarah Jenkins");

        VisitResponseDto mockVisit = new VisitResponseDto();
        mockVisit.setId(77L);
        mockVisit.setPropertyId(1L);
        mockVisit.setStatus("SCHEDULED");

        when(propertyServiceClient.getPropertyById(1L, false)).thenReturn(mockProp);
        when(visitServiceClient.scheduleVisit(any(VisitRequestDto.class))).thenReturn(mockVisit);
        when(inquiryRepository.save(any(Inquiry.class))).thenAnswer(invocation -> {
            Inquiry saved = invocation.getArgument(0);
            saved.setId(200L);
            return saved;
        });

        InquiryResponse resp = inquiryService.createInquiry(req);

        assertNotNull(resp);
        assertEquals(200L, resp.getId());
        assertEquals("Waterfront Villa", resp.getPropertyTitle());
        assertEquals(77L, resp.getScheduledVisitId());
        assertEquals(InquiryStatus.IN_PROGRESS, resp.getStatus());

        // Verify Inquiry -> Property inter-service communication
        verify(propertyServiceClient, times(1)).getPropertyById(1L, false);
        verify(propertyServiceClient, times(1)).incrementInquiryCount(1L);

        // Verify Inquiry -> Visit inter-service communication
        verify(visitServiceClient, times(1)).scheduleVisit(any(VisitRequestDto.class));
        verify(inquiryRepository, times(1)).save(any(Inquiry.class));
    }

    @Test
    void testRespondToInquiry() {
        when(inquiryRepository.findById(200L)).thenReturn(Optional.of(sampleInquiry));
        when(inquiryRepository.save(any(Inquiry.class))).thenReturn(sampleInquiry);

        InquiryResponse resp = inquiryService.respondToInquiry(200L, "The seller is willing to consider reasonable offers.");

        assertNotNull(resp);
        assertEquals("The seller is willing to consider reasonable offers.", sampleInquiry.getAgentResponse());
        assertEquals(InquiryStatus.RESOLVED, sampleInquiry.getStatus());
    }

    @Test
    void testUpdateStatus() {
        when(inquiryRepository.findById(200L)).thenReturn(Optional.of(sampleInquiry));
        when(inquiryRepository.save(any(Inquiry.class))).thenReturn(sampleInquiry);

        InquiryResponse resp = inquiryService.updateStatus(200L, InquiryStatus.CLOSED);

        assertNotNull(resp);
        assertEquals(InquiryStatus.CLOSED, sampleInquiry.getStatus());
    }

    @Test
    void testSearchInquiries() {
        when(inquiryRepository.searchInquiries(null, null, null, null))
                .thenReturn(Collections.singletonList(sampleInquiry));

        List<InquiryResponse> list = inquiryService.searchInquiries(null, null, null, null);

        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }
}
