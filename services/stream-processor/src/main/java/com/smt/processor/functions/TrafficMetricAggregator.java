package com.smt.processor.functions;

import com.smt.common.events.VehicleDetectionEvent;
import org.apache.flink.api.common.functions.AggregateFunction;

import java.util.HashSet;
import java.util.Set;

public class TrafficMetricAggregator
        implements AggregateFunction<VehicleDetectionEvent, TrafficMetricAggregator.Accumulator, TrafficMetricAggregator.Accumulator> {

    public static class Accumulator {
        String locationId;
        long count = 0;
        Set<String> uniquePlates = new HashSet<>();
        double speedSum = 0;
        double maxSpeed = 0;
        long windowStartMs = Long.MAX_VALUE;
        long windowEndMs = Long.MIN_VALUE;
    }

    @Override
    public Accumulator createAccumulator() {
        return new Accumulator();
    }

    @Override
    public Accumulator add(VehicleDetectionEvent event, Accumulator acc) {
        acc.locationId = event.getLocationId();
        acc.count++;
        acc.uniquePlates.add(event.getLicensePlate());
        if (event.getSpeedKmh() != null) {
            acc.speedSum += event.getSpeedKmh();
            acc.maxSpeed = Math.max(acc.maxSpeed, event.getSpeedKmh());
        }
        long ts = event.getDetectedAt().toEpochMilli();
        acc.windowStartMs = Math.min(acc.windowStartMs, ts);
        acc.windowEndMs = Math.max(acc.windowEndMs, ts);
        return acc;
    }

    @Override
    public Accumulator getResult(Accumulator acc) {
        return acc;
    }

    @Override
    public Accumulator merge(Accumulator a, Accumulator b) {
        a.count += b.count;
        a.uniquePlates.addAll(b.uniquePlates);
        a.speedSum += b.speedSum;
        a.maxSpeed = Math.max(a.maxSpeed, b.maxSpeed);
        a.windowStartMs = Math.min(a.windowStartMs, b.windowStartMs);
        a.windowEndMs = Math.max(a.windowEndMs, b.windowEndMs);
        return a;
    }
}