package com.primehaven.visit.service;

import com.primehaven.visit.client.PropertyServiceClient;
import com.primehaven.visit.dto.PropertyDto;
import com.primehaven.visit.dto.VisitRequest;
import com.primehaven.visit.dto.VisitResponse;
import com.primehaven.visit.model.Visit;
import com.primehaven.visit.model.VisitStatus;
import com.primehaven.visit.repository.VisitRepository;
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
class VisitServiceTest {

    @Mock
    private VisitRepository visitRepository;

    @Mock
    private PropertyServiceClient propertyServiceClient;

    @InjectMocks
    private VisitService visitService;

    private Visit sampleVisit;

    @BeforeEach
    void setUp() {
        sampleVisit = new Visit();
        sampleVisit.setId(100L);
        sampleVisit.setPropertyId(1L);
        sampleVisit.setPropertyTitle("The Grand Azure Waterfront Villa");
        sampleVisit.setClientId(3L);
        sampleVisit.setClientName("John Doe");
        sampleVisit.setScheduledDate(LocalDate.now().plusDays(2));
        sampleVisit.setTimeSlot("10:00 AM - 11:00 AM");
        sampleVisit.setStatus(VisitStatus.SCHEDULED);
    }

    @Test
    void testScheduleVisitWithInterServicePropertyCall() {
        VisitRequest req = new VisitRequest();
        req.setPropertyId(1L);
        req.setClientId(3L);
        req.setClientName("John Doe");
        req.setScheduledDate(LocalDate.now().plusDays(2));
        req.setTimeSlot("10:00 AM - 11:00 AM");

        PropertyDto mockProperty = new PropertyDto();
        mockProperty.setId(1L);
        mockProperty.setTitle("The Grand Azure Waterfront Villa");
        mockProperty.setAddress("742 Ocean Drive");
        mockProperty.setCity("Miami");
        mockProperty.setAgentId(2L);
        mockProperty.setAgentName("Sarah Jenkins");

        when(propertyServiceClient.getPropertyById(1L, false)).thenReturn(mockProperty);
        when(visitRepository.save(any(Visit.class))).thenReturn(sampleVisit);

        VisitResponse resp = visitService.scheduleVisit(req);

        assertNotNull(resp);
        assertEquals(100L, resp.getId());
        assertEquals("The Grand Azure Waterfront Villa", resp.getPropertyTitle());
        verify(propertyServiceClient, times(1)).getPropertyById(1L, false);
        verify(propertyServiceClient, times(1)).incrementVisitCount(1L);
        verify(visitRepository, times(1)).save(any(Visit.class));
    }

    @Test
    void testGetVisitById() {
        when(visitRepository.findById(100L)).thenReturn(Optional.of(sampleVisit));

        VisitResponse resp = visitService.getVisitById(100L);

        assertNotNull(resp);
        assertEquals(100L, resp.getId());
        assertEquals(VisitStatus.SCHEDULED, resp.getStatus());
    }

    @Test
    void testUpdateStatus() {
        when(visitRepository.findById(100L)).thenReturn(Optional.of(sampleVisit));
        when(visitRepository.save(any(Visit.class))).thenReturn(sampleVisit);

        VisitResponse resp = visitService.updateStatus(100L, VisitStatus.CONFIRMED, "Buyer confirmed via call");

        assertNotNull(resp);
        assertEquals(VisitStatus.CONFIRMED, sampleVisit.getStatus());
        assertEquals("Buyer confirmed via call", sampleVisit.getFeedback());
    }

    @Test
    void testCancelVisit() {
        when(visitRepository.findById(100L)).thenReturn(Optional.of(sampleVisit));
        when(visitRepository.save(any(Visit.class))).thenReturn(sampleVisit);

        VisitResponse resp = visitService.cancelVisit(100L, "Schedule conflict");

        assertNotNull(resp);
        assertEquals(VisitStatus.CANCELLED, sampleVisit.getStatus());
    }

    @Test
    void testGetVisitsByProperty() {
        when(visitRepository.findByPropertyId(1L)).thenReturn(Collections.singletonList(sampleVisit));

        List<VisitResponse> list = visitService.getVisitsByProperty(1L);

        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }
}
