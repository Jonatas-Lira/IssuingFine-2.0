package com.smt.trajectory.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.io.Serializable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vehicle_passages", indexes = {
        @Index(name = "idx_plate_detected", columnList = "license_plate, detected_at"),
        @Index(name = "idx_location_detected", columnList = "location_id, detected_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehiclePassage implements Serializable{

    @Id
    @UuidGenerator
    private UUID id;

    @Column(name = "license_plate", nullable = false, length = 10)
    private String licensePlate;

    @Column(name = "camera_id", nullable = false)
    private String cameraId;

    @Column(name = "location_id", nullable = false)
    private String locationId;

    @Column(name = "speed_kmh")
    private Double speedKmh;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;
}