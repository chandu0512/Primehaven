package com.primehaven.property.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.primehaven.property.dto.PropertyRequest;
import com.primehaven.property.dto.PropertyResponse;
import com.primehaven.property.dto.PropertyStatusUpdateDto;
import com.primehaven.property.model.ListingType;
import com.primehaven.property.model.PropertyStatus;
import com.primehaven.property.model.PropertyType;
import com.primehaven.property.service.PropertyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PropertyController.class)
class PropertyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PropertyService propertyService;

    @Test
    void testCreatePropertyEndpoint() throws Exception {
        PropertyRequest req = new PropertyRequest();
        req.setTitle("Modern Suburban Home");
        req.setPropertyType(PropertyType.VILLA);
        req.setListingType(ListingType.FOR_SALE);
        req.setPrice(new BigDecimal("750000.00"));
        req.setAddress("45 Pine St");
        req.setCity("Dallas");

        PropertyResponse res = new PropertyResponse();
        res.setId(10L);
        res.setTitle("Modern Suburban Home");
        res.setPropertyType(PropertyType.VILLA);
        res.setPrice(new BigDecimal("750000.00"));

        when(propertyService.createProperty(any(PropertyRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Modern Suburban Home"));
    }

    @Test
    void testGetPropertiesEndpoint() throws Exception {
        PropertyResponse res = new PropertyResponse();
        res.setId(1L);
        res.setTitle("Penthouse");

        when(propertyService.searchProperties(null, null, null, null, null))
                .thenReturn(Collections.singletonList(res));

        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void testUpdateStatusEndpoint() throws Exception {
        PropertyStatusUpdateDto updateDto = new PropertyStatusUpdateDto(PropertyStatus.SOLD);
        PropertyResponse res = new PropertyResponse();
        res.setId(1L);
        res.setStatus(PropertyStatus.SOLD);

        when(propertyService.updateStatus(eq(1L), eq(PropertyStatus.SOLD))).thenReturn(res);

        mockMvc.perform(patch("/api/properties/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLD"));
    }
}
