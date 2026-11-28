package com.primehaven.inquiry.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.primehaven.inquiry.dto.InquiryReplyRequest;
import com.primehaven.inquiry.dto.InquiryRequest;
import com.primehaven.inquiry.dto.InquiryResponse;
import com.primehaven.inquiry.dto.InquiryStatusUpdateDto;
import com.primehaven.inquiry.model.InquiryStatus;
import com.primehaven.inquiry.service.InquiryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InquiryController.class)
class InquiryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockBean
    private InquiryService inquiryService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testCreateInquiryEndpoint() throws Exception {
        InquiryRequest req = new InquiryRequest();
        req.setPropertyId(1L);
        req.setClientId(3L);
        req.setClientName("John Doe");
        req.setClientEmail("john@example.com");
        req.setSubject("Villa Pricing");
        req.setMessage("Is the price negotiable?");

        InquiryResponse res = new InquiryResponse();
        res.setId(10L);
        res.setPropertyId(1L);
        res.setSubject("Villa Pricing");
        res.setStatus(InquiryStatus.NEW);

        when(inquiryService.createInquiry(any(InquiryRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.subject").value("Villa Pricing"));
    }

    @Test
    void testGetInquiriesEndpoint() throws Exception {
        InquiryResponse res = new InquiryResponse();
        res.setId(10L);

        when(inquiryService.searchInquiries(null, null, null, null))
                .thenReturn(Collections.singletonList(res));

        mockMvc.perform(get("/api/inquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void testRespondToInquiryEndpoint() throws Exception {
        InquiryReplyRequest reply = new InquiryReplyRequest("We can schedule a phone consultation.");
        InquiryResponse res = new InquiryResponse();
        res.setId(10L);
        res.setStatus(InquiryStatus.RESOLVED);
        res.setAgentResponse("We can schedule a phone consultation.");

        when(inquiryService.respondToInquiry(eq(10L), eq("We can schedule a phone consultation."))).thenReturn(res);

        mockMvc.perform(post("/api/inquiries/10/respond")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reply)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }
}
