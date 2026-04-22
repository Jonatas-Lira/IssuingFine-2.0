package com.smt.trajectory.repository;

import com.smt.trajectory.model.VehiclePassage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface VehiclePassageRepository extends JpaRepository<VehiclePassage, UUID> {

    List<VehiclePassage> findByLicensePlateOrderByDetectedAtDesc(String licensePlate);

    List<VehiclePassage> findByLicensePlateAndDetectedAtBetweenOrderByDetectedAtDesc(
            String licensePlate, Instant from, Instant to);

    List<VehiclePassage> findByLocationIdAndDetectedAtBetweenOrderByDetectedAtDesc(
            String locationId, Instant from, Instant to);

    @Query("SELECT DISTINCT vp.licensePlate FROM VehiclePassage vp " +
           "WHERE vp.locationId = :locationId " +
           "AND vp.detectedAt BETWEEN :from AND :to")
    List<String> findDistinctPlatesByLocationAndPeriod(
            @Param("locationId") String locationId,
            @Param("from") Instant from,
            @Param("to") Instant to);
}