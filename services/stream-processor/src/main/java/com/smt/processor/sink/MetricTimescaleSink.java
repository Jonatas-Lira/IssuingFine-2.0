package com.smt.processor.sink;

import com.smt.common.events.TrafficMetricEvent;
import org.apache.flink.connector.jdbc.JdbcConnectionOptions;
import org.apache.flink.connector.jdbc.JdbcExecutionOptions;
import org.apache.flink.connector.jdbc.JdbcSink;
import org.apache.flink.streaming.api.functions.sink.SinkFunction;

import java.sql.Timestamp;

public class MetricTimescaleSink implements SinkFunction<TrafficMetricEvent> {

    private static final String INSERT_SQL =
            "INSERT INTO traffic_metrics " +
            "(location_id, vehicle_count, unique_vehicle_count, avg_speed_kmh, max_speed_kmh, window_start, window_end) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (location_id, window_start) DO UPDATE SET " +
            "vehicle_count = EXCLUDED.vehicle_count, " +
            "unique_vehicle_count = EXCLUDED.unique_vehicle_count";

    private final SinkFunction<TrafficMetricEvent> jdbcSink;

    public MetricTimescaleSink() {
        String jdbcUrl = System.getenv().getOrDefault(
                "TIMESCALE_URL", "jdbc:postgresql://localhost:5432/smtdb");

        this.jdbcSink = JdbcSink.sink(
                INSERT_SQL,
                (stmt, event) -> {
                    stmt.setString(1, event.getLocationId());
                    stmt.setLong(2, event.getVehicleCount());
                    stmt.setLong(3, event.getUniqueVehicleCount());
                    stmt.setDouble(4, event.getAverageSpeedKmh());
                    stmt.setDouble(5, event.getMaxSpeedKmh());
                    stmt.setTimestamp(6, Timestamp.from(event.getWindowStart()));
                    stmt.setTimestamp(7, Timestamp.from(event.getWindowEnd()));
                },
                JdbcExecutionOptions.builder()
                        .withBatchSize(100)
                        .withBatchIntervalMs(5000)
                        .withMaxRetries(3)
                        .build(),
                new JdbcConnectionOptions.JdbcConnectionOptionsBuilder()
                        .withUrl(jdbcUrl)
                        .withDriverName("org.postgresql.Driver")
                        .withUsername(System.getenv().getOrDefault("POSTGRES_USER", "smt"))
                        .withPassword(System.getenv().getOrDefault("POSTGRES_PASSWORD", "smt"))
                        .build()
        );
    }

    @Override
    public void invoke(TrafficMetricEvent value, Context context) throws Exception {
        jdbcSink.invoke(value, context);
    }
}