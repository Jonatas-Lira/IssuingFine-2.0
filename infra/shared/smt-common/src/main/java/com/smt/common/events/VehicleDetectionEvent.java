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
public class VehicleDetectionEvent {

    private String eventId;
    private String cameraId;
    private String locationId;
    private String licensePlate;
    private Double speedKmh;
    private Double latitude;
    private Double longitude;
    private String photoUrl;       

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant detectedAt;
}