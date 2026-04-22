package com.smt.processor.functions;

import com.smt.common.events.InfractionEvent;
import com.smt.common.events.VehicleDetectionEvent;
import org.apache.flink.api.common.functions.RichFlatMapFunction;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.util.Collector;

import java.util.Map;
import java.util.UUID;

public class InfractionDetector extends RichFlatMapFunction<VehicleDetectionEvent, InfractionEvent> {

    private transient Map<String, Double> speedLimits;

    private static final double DEFAULT_SPEED_LIMIT = 80.0;
    private static final double INFRACTION_TOLERANCE_KMH = 5.0;

    @Override
    public void open(Configuration parameters) {
        speedLimits = Map.of(
                "LOC-001", 60.0,
                "LOC-002", 80.0,
                "LOC-003", 100.0,
                "LOC-004", 40.0  
        );
    }

    @Override
    public void flatMap(VehicleDetectionEvent event, Collector<InfractionEvent> out) {
        if (event.getSpeedKmh() == null) return;

        double limit = speedLimits.getOrDefault(event.getLocationId(), DEFAULT_SPEED_LIMIT);

        if (event.getSpeedKmh() > (limit + INFRACTION_TOLERANCE_KMH)) {
            out.collect(InfractionEvent.builder()
                    .infractionId(UUID.randomUUID().toString())
                    .licensePlate(event.getLicensePlate())
                    .cameraId(event.getCameraId())
                    .locationId(event.getLocationId())
                    .detectedSpeedKmh(event.getSpeedKmh())
                    .speedLimitKmh(limit)
                    .photoUrl(event.getPhotoUrl())
                    .occurredAt(event.getDetectedAt())
                    .build());
        }
    }
}