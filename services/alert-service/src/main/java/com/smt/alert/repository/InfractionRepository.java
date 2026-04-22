package com.smt.alert.repository;

import com.smt.alert.model.Infraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfractionRepository extends JpaRepository<Infraction, String> {
    List<Infraction> findByLicensePlate(String licensePlate);
    List<Infraction> findByStatus(Infraction.InfractionStatus status);

    @Query(value = "SELECT COUNT(*) FROM infractions WHERE location_id = :locationId AND DATE(occurred_at) = CAST(:date AS DATE)", nativeQuery = true)
    Long countByLocationAndDate(@Param("locationId") String locationId, @Param("date") String date);
}