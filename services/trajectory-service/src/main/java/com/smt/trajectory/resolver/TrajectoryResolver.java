package com.smt.trajectory.resolver;

import com.smt.trajectory.model.VehiclePassage;
import com.smt.trajectory.repository.VehiclePassageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class TrajectoryResolver {

    private final VehiclePassageRepository repository;

    @QueryMapping
    public List<VehiclePassage> trajectoryByPlate(@Argument(name = "licensePlate") String licensePlate) {
        log.info("Querying trajectory for plate: {}", licensePlate);
        return repository.findByLicensePlateOrderByDetectedAtDesc(licensePlate);
    }

    @QueryMapping
    public List<VehiclePassage> trajectoryByPlateAndPeriod(
            @Argument("licensePlate") String licensePlate,
            @Argument("from") String from,
            @Argument("to") String to) {
        return repository.findByLicensePlateAndDetectedAtBetweenOrderByDetectedAtDesc(
                licensePlate, Instant.parse(from), Instant.parse(to));
    }

    @QueryMapping
    public List<VehiclePassage> passagesByLocation(
            @Argument("locationId") String locationId,
            @Argument("from") String from,
            @Argument("to") String to) {
        return repository.findByLocationIdAndDetectedAtBetweenOrderByDetectedAtDesc(
                locationId, Instant.parse(from), Instant.parse(to));
    }

    @QueryMapping
    public List<String> distinctPlatesByLocation(
            @Argument("locationId") String locationId,
            @Argument("from") String from,
            @Argument("to") String to) {
        return repository.findDistinctPlatesByLocationAndPeriod(
                locationId, Instant.parse(from), Instant.parse(to));
    }
}