package com.smt.ingestion.controller;

import com.smt.ingestion.producer.DetectionEventProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@RestController
@RequestMapping("/detections")
@RequiredArgsConstructor
public class IngestionController {

    private final DetectionEventProducer producer;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Void> ingest(@Valid @RequestBody DetectionRequest request) {
        log.debug("Received detection: camera={}, plate={}", request.getCameraId(), request.getLicensePlate());
        return producer.publish(request);
    }

    @Data
    public static class DetectionRequest {
        @NotBlank
        private String cameraId;

        @NotBlank
        private String locationId;

        @NotBlank
        private String licensePlate;

        @NotNull
        private Double speedKmh;

        @NotNull
        private Double latitude;

        @NotNull
        private Double longitude;

        private String photoUrl;

        private Instant detectedAt = Instant.now();
    }
}