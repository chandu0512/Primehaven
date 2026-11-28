package com.primehaven.inquiry.client;

import com.primehaven.inquiry.dto.VisitRequestDto;
import com.primehaven.inquiry.dto.VisitResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "visit-service", path = "/api/visits")
public interface VisitServiceClient {

    @PostMapping
    VisitResponseDto scheduleVisit(@RequestBody VisitRequestDto request);
}
