package com.primehaven.visit.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.primehaven.visit.dto.VisitRequest;
import com.primehaven.visit.dto.VisitResponse;
import com.primehaven.visit.dto.VisitStatusUpdateDto;
import com.primehaven.visit.model.VisitStatus;
import com.primehaven.visit.service.VisitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VisitController.class)
class VisitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockBean
    private VisitService visitService;

    @BeforeEach
    void init() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testScheduleVisitEndpoint() throws Exception {
        VisitRequest req = new VisitRequest();
        req.setPropertyId(1L);
        req.setClientId(3L);
        req.setClientName("John Doe");
        req.setScheduledDate(LocalDate.now().plusDays(1));
        req.setTimeSlot("10:00 AM - 11:00 AM");

        VisitResponse resp = new VisitResponse();
        resp.setId(50L);
        resp.setPropertyId(1L);
        resp.setClientId(3L);
        resp.setStatus(VisitStatus.SCHEDULED);

        when(visitService.scheduleVisit(any(VisitRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void testGetVisitsEndpoint() throws Exception {
        VisitResponse resp = new VisitResponse();
        resp.setId(50L);

        when(visitService.searchVisits(null, null, null, null))
                .thenReturn(Collections.singletonList(resp));

        mockMvc.perform(get("/api/visits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(50));
    }

    @Test
    void testUpdateVisitStatusEndpoint() throws Exception {
        VisitStatusUpdateDto dto = new VisitStatusUpdateDto(VisitStatus.CONFIRMED, "Agent confirmed");
        VisitResponse resp = new VisitResponse();
        resp.setId(50L);
        resp.setStatus(VisitStatus.CONFIRMED);
        resp.setFeedback("Agent confirmed");

        when(visitService.updateStatus(eq(50L), eq(VisitStatus.CONFIRMED), eq("Agent confirmed"))).thenReturn(resp);

        mockMvc.perform(patch("/api/visits/50/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
