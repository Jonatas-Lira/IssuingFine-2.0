package com.smt.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehiclePassageDTO {
    private String licensePlate;
    private String locationId;
    private String cameraId;
    private Double speedKmh;
    private Double latitude;
    private Double longitude;
    private String photoUrl;
    private Instant detectedAt;
}