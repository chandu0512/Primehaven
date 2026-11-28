package com.primehaven.property.service;

import com.primehaven.property.client.VisitServiceClient;
import com.primehaven.property.dto.PropertyRequest;
import com.primehaven.property.dto.PropertyResponse;
import com.primehaven.property.dto.VisitSummaryDto;
import com.primehaven.property.model.Property;
import com.primehaven.property.model.PropertyStatus;
import com.primehaven.property.model.PropertyType;
import com.primehaven.property.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PropertyService {

    private static final Logger logger = LoggerFactory.getLogger(PropertyService.class);

    private final PropertyRepository propertyRepository;
    private final VisitServiceClient visitServiceClient;

    public PropertyService(PropertyRepository propertyRepository,
                           @Autowired(required = false) VisitServiceClient visitServiceClient) {
        this.propertyRepository = propertyRepository;
        this.visitServiceClient = visitServiceClient;
    }

    @Transactional
    public PropertyResponse createProperty(PropertyRequest request) {
        Property property = new Property();
        mapRequestToEntity(request, property);
        Property saved = propertyRepository.save(property);
        return mapEntityToResponse(saved, null);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> searchProperties(PropertyStatus status, String city, PropertyType type,
                                                   BigDecimal minPrice, BigDecimal maxPrice) {
        List<Property> properties;
        if (status == null && (city == null || city.isBlank()) && type == null && minPrice == null && maxPrice == null) {
            properties = propertyRepository.findAll();
        } else {
            String cityParam = (city != null && !city.isBlank()) ? city.trim() : null;
            properties = propertyRepository.searchProperties(status, cityParam, type, minPrice, maxPrice);
        }

        return properties.stream()
                .map(p -> mapEntityToResponse(p, null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PropertyResponse getPropertyById(Long id, boolean includeVisits) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));

        List<VisitSummaryDto> visits = null;
        if (includeVisits && visitServiceClient != null) {
            try {
                visits = visitServiceClient.getVisitsByPropertyId(id);
            } catch (Exception e) {
                logger.warn("Could not retrieve scheduled visits from VisitService for property {}: {}", id, e.getMessage());
                visits = Collections.emptyList();
            }
        }

        return mapEntityToResponse(property, visits);
    }

    @Transactional
    public PropertyResponse updateProperty(Long id, PropertyRequest request) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));

        mapRequestToEntity(request, property);
        Property updated = propertyRepository.save(property);
        return mapEntityToResponse(updated, null);
    }

    @Transactional
    public PropertyResponse updateStatus(Long id, PropertyStatus newStatus) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));

        property.setStatus(newStatus);
        Property updated = propertyRepository.save(property);
        return mapEntityToResponse(updated, null);
    }

    @Transactional
    public void deleteProperty(Long id) {
        if (!propertyRepository.existsById(id)) {
            throw new IllegalArgumentException("Property not found with id: " + id);
        }
        propertyRepository.deleteById(id);
    }

    @Transactional
    public PropertyResponse incrementInquiryCount(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));

        property.setInquiryCount(property.getInquiryCount() + 1);
        Property saved = propertyRepository.save(property);
        return mapEntityToResponse(saved, null);
    }

    @Transactional
    public PropertyResponse incrementVisitCount(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));

        property.setVisitCount(property.getVisitCount() + 1);
        Property saved = propertyRepository.save(property);
        return mapEntityToResponse(saved, null);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> getPropertiesByAgent(Long agentId) {
        return propertyRepository.findByAgentId(agentId).stream()
                .map(p -> mapEntityToResponse(p, null))
                .collect(Collectors.toList());
    }

    private void mapRequestToEntity(PropertyRequest request, Property property) {
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setListingType(request.getListingType());
        property.setPrice(request.getPrice());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setAreaSqFt(request.getAreaSqFt());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setState(request.getState());
        property.setZipCode(request.getZipCode());
        if (request.getStatus() != null) {
            property.setStatus(request.getStatus());
        }
        property.setAgentId(request.getAgentId());
        property.setAgentName(request.getAgentName());
        property.setAgentEmail(request.getAgentEmail());
    }

    private PropertyResponse mapEntityToResponse(Property property, List<VisitSummaryDto> visits) {
        PropertyResponse resp = new PropertyResponse();
        resp.setId(property.getId());
        resp.setTitle(property.getTitle());
        resp.setDescription(property.getDescription());
        resp.setPropertyType(property.getPropertyType());
        resp.setListingType(property.getListingType());
        resp.setPrice(property.getPrice());
        resp.setBedrooms(property.getBedrooms());
        resp.setBathrooms(property.getBathrooms());
        resp.setAreaSqFt(property.getAreaSqFt());
        resp.setAddress(property.getAddress());
        resp.setCity(property.getCity());
        resp.setState(property.getState());
        resp.setZipCode(property.getZipCode());
        resp.setStatus(property.getStatus());
        resp.setAgentId(property.getAgentId());
        resp.setAgentName(property.getAgentName());
        resp.setAgentEmail(property.getAgentEmail());
        resp.setInquiryCount(property.getInquiryCount());
        resp.setVisitCount(property.getVisitCount());
        resp.setCreatedAt(property.getCreatedAt());
        resp.setUpdatedAt(property.getUpdatedAt());
        resp.setScheduledVisits(visits);
        return resp;
    }
}
