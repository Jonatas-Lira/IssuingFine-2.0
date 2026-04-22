package com.smt.common.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfractionEvent {

    private String infractionId;
    private String licensePlate;
    private String cameraId;
    private String locationId;
    private Double detectedSpeedKmh;
    private Double speedLimitKmh;
    private String photoUrl;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant occurredAt;
}