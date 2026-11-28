package com.primehaven.visit.client;

import com.primehaven.visit.dto.PropertyDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "property-service", path = "/api/properties")
public interface PropertyServiceClient {

    @GetMapping("/{id}")
    PropertyDto getPropertyById(@PathVariable("id") Long id,
                               @RequestParam(name = "includeVisits", defaultValue = "false") boolean includeVisits);

    @PostMapping("/{id}/increment-visit")
    void incrementVisitCount(@PathVariable("id") Long id);
}
