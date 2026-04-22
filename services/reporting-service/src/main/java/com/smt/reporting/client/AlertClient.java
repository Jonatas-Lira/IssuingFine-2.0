package com.smt.reporting.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "alert-service", url = "${ALERT_SERVICE_URL:http://alert-service:8082}")
public interface AlertClient {

    @GetMapping("/infractions/count")
    Long getInfractionsCountByLocation(@RequestParam("locationId") String locationId,
            @RequestParam("date") String date);
}