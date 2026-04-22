package com.smt.ingestion.producer;

import com.smt.common.events.VehicleDetectionEvent;
import com.smt.ingestion.controller.IngestionController.DetectionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DetectionEventProducer {

    public static final String TOPIC = "vehicle-detections";

    private final KafkaTemplate<String, VehicleDetectionEvent> kafkaTemplate;

    public Mono<Void> publish(DetectionRequest request) {
        VehicleDetectionEvent event = VehicleDetectionEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .cameraId(request.getCameraId())
                .locationId(request.getLocationId())
                .licensePlate(request.getLicensePlate())
                .speedKmh(request.getSpeedKmh())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .photoUrl(request.getPhotoUrl())
                .detectedAt(request.getDetectedAt())
                .build();

        return Mono.fromFuture(
                kafkaTemplate.send(TOPIC, request.getCameraId(), event)).subscribeOn(Schedulers.boundedElastic())
                .then();
    }
}