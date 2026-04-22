package com.smt.processor.functions;

import com.smt.common.events.TrafficMetricEvent;
import org.apache.flink.streaming.api.functions.windowing.ProcessWindowFunction;
import org.apache.flink.streaming.api.windowing.windows.TimeWindow;
import org.apache.flink.util.Collector;

import java.time.Instant;

public class UniqueVehicleCounter
        extends ProcessWindowFunction<TrafficMetricAggregator.Accumulator, TrafficMetricEvent, String, TimeWindow> {

    @Override
    public void process(String locationId,
                        Context context,
                        Iterable<TrafficMetricAggregator.Accumulator> elements,
                        Collector<TrafficMetricEvent> out) {

        TrafficMetricAggregator.Accumulator acc = elements.iterator().next();
        double avgSpeed = acc.count > 0 ? acc.speedSum / acc.count : 0;

        out.collect(TrafficMetricEvent.builder()
                .locationId(locationId)
                .vehicleCount(acc.count)
                .uniqueVehicleCount((long) acc.uniquePlates.size())
                .averageSpeedKmh(Math.round(avgSpeed * 100.0) / 100.0)
                .maxSpeedKmh(acc.maxSpeed)
                .windowStart(Instant.ofEpochMilli(context.window().getStart()))
                .windowEnd(Instant.ofEpochMilli(context.window().getEnd()))
                .build());
    }
}