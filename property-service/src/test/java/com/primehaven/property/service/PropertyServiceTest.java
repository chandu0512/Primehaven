package com.primehaven.property.service;

import com.primehaven.property.client.VisitServiceClient;
import com.primehaven.property.dto.PropertyRequest;
import com.primehaven.property.dto.PropertyResponse;
import com.primehaven.property.model.ListingType;
import com.primehaven.property.model.Property;
import com.primehaven.property.model.PropertyStatus;
import com.primehaven.property.model.PropertyType;
import com.primehaven.property.repository.PropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private VisitServiceClient visitServiceClient;

    @InjectMocks
    private PropertyService propertyService;

    private Property sampleProperty;

    @BeforeEach
    void setUp() {
        sampleProperty = new Property();
        sampleProperty.setId(1L);
        sampleProperty.setTitle("Sunny Beachside Condo");
        sampleProperty.setPropertyType(PropertyType.APARTMENT);
        sampleProperty.setListingType(ListingType.FOR_SALE);
        sampleProperty.setPrice(new BigDecimal("450000.00"));
        sampleProperty.setCity("Miami");
        sampleProperty.setAddress("123 Ocean Blvd");
        sampleProperty.setStatus(PropertyStatus.AVAILABLE);
        sampleProperty.setAgentId(2L);
        sampleProperty.setInquiryCount(0);
        sampleProperty.setVisitCount(0);
    }

    @Test
    void testCreateProperty() {
        PropertyRequest req = new PropertyRequest();
        req.setTitle("Sunny Beachside Condo");
        req.setPropertyType(PropertyType.APARTMENT);
        req.setListingType(ListingType.FOR_SALE);
        req.setPrice(new BigDecimal("450000.00"));
        req.setCity("Miami");
        req.setAddress("123 Ocean Blvd");
        req.setAgentId(2L);

        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        PropertyResponse resp = propertyService.createProperty(req);

        assertNotNull(resp);
        assertEquals(1L, resp.getId());
        assertEquals("Sunny Beachside Condo", resp.getTitle());
        verify(propertyRepository, times(1)).save(any(Property.class));
    }

    @Test
    void testGetPropertyById() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));

        PropertyResponse resp = propertyService.getPropertyById(1L, false);

        assertNotNull(resp);
        assertEquals(1L, resp.getId());
        assertEquals("Miami", resp.getCity());
    }

    @Test
    void testUpdateStatus() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        PropertyResponse resp = propertyService.updateStatus(1L, PropertyStatus.SOLD);

        assertNotNull(resp);
        assertEquals(PropertyStatus.SOLD, sampleProperty.getStatus());
    }

    @Test
    void testIncrementInquiryCount() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        PropertyResponse resp = propertyService.incrementInquiryCount(1L);

        assertNotNull(resp);
        assertEquals(1, sampleProperty.getInquiryCount());
    }

    @Test
    void testIncrementVisitCount() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        PropertyResponse resp = propertyService.incrementVisitCount(1L);

        assertNotNull(resp);
        assertEquals(1, sampleProperty.getVisitCount());
    }

    @Test
    void testSearchProperties() {
        when(propertyRepository.findAll()).thenReturn(Collections.singletonList(sampleProperty));

        List<PropertyResponse> results = propertyService.searchProperties(null, null, null, null, null);

        assertFalse(results.isEmpty());
        assertEquals(1, results.size());
    }
}
