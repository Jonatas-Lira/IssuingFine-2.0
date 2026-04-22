package com.smt.alert.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "infractions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Infraction {

    @Id
    @UuidGenerator
    private String id;

    @Column(name = "license_plate", nullable = false)
    private String licensePlate;

    @Column(name = "camera_id", nullable = false)
    private String cameraId;

    @Column(name = "location_id", nullable = false)
    private String locationId;

    @Column(name = "detected_speed_kmh")
    private Double detectedSpeedKmh;

    @Column(name = "speed_limit_kmh")
    private Double speedLimitKmh;

    @Column(name = "photo_url")
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InfractionStatus status;

    @Column(name = "owner_email")
    private String ownerEmail;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    public enum InfractionStatus {
        PENDING,       
        NOTIFIED,      
        FAILED         
    }
}