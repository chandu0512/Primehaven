package com.primehaven.property.client;

import com.primehaven.property.dto.VisitSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "visit-service", path = "/api/visits")
public interface VisitServiceClient {

    @GetMapping("/property/{propertyId}")
    List<VisitSummaryDto> getVisitsByPropertyId(@PathVariable("propertyId") Long propertyId);
}
