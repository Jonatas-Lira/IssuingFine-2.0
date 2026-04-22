package com.smt.trajectory.consumer;

import com.smt.common.events.VehicleDetectionEvent;
import com.smt.trajectory.model.VehiclePassage;
import com.smt.trajectory.repository.VehiclePassageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DetectionConsumer {

    private final VehiclePassageRepository repository;

    @KafkaListener(topics = "vehicle-detections", groupId = "trajectory-service")
    public void consume(VehicleDetectionEvent event) {
        try {
            VehiclePassage passage = VehiclePassage.builder()
                    .licensePlate(event.getLicensePlate())
                    .cameraId(event.getCameraId())
                    .locationId(event.getLocationId())
                    .speedKmh(event.getSpeedKmh())
                    .latitude(event.getLatitude())
                    .longitude(event.getLongitude())
                    .photoUrl(event.getPhotoUrl())
                    .detectedAt(event.getDetectedAt())
                    .build();
            repository.save(passage);
            log.debug("Saved passage for plate={}", event.getLicensePlate());
        } catch (Exception e) {
            log.error("Failed to persist passage for event {}: {}", event.getEventId(), e.getMessage());
        }
    }
}