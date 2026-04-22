package com.smt.alert.consumer;

import lombok.extern.slf4j.Slf4j;
import com.smt.alert.model.Infraction;
import com.smt.alert.notifier.EmailNotifier;
import com.smt.alert.repository.InfractionRepository;
import com.smt.common.events.InfractionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class InfractionConsumer {

    private final InfractionRepository repository;
    private final EmailNotifier emailNotifier;

    @KafkaListener(topics = "infractions", groupId = "alert-service")
    public void consume(InfractionEvent event, Acknowledgment ack) {
        log.info("Infraction received: plate={}, speed={}, limit={}",
                event.getLicensePlate(), event.getDetectedSpeedKmh(), event.getSpeedLimitKmh());

        Infraction infraction = Infraction.builder()
                .id(event.getInfractionId())
                .licensePlate(event.getLicensePlate())
                .cameraId(event.getCameraId())
                .locationId(event.getLocationId())
                .detectedSpeedKmh(event.getDetectedSpeedKmh())
                .speedLimitKmh(event.getSpeedLimitKmh())
                .photoUrl(event.getPhotoUrl())
                .occurredAt(event.getOccurredAt())
                .status(Infraction.InfractionStatus.PENDING)
                .build();

        repository.save(infraction);

        emailNotifier.notifyAsync(infraction);

        ack.acknowledge();
    }
}