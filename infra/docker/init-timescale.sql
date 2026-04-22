CREATE TABLE IF NOT EXISTS traffic_metrics (
    location_id          VARCHAR(100),
    window_start         TIMESTAMP NOT NULL,
    window_end           TIMESTAMP NOT NULL,
    vehicle_count        INT,
    unique_vehicle_count INT,
    avg_speed_kmh        DOUBLE PRECISION,
    max_speed_kmh        DOUBLE PRECISION,
    PRIMARY KEY (location_id, window_start)
);

SELECT create_hypertable('traffic_metrics', 'window_start', if_not_exists => TRUE);

INSERT INTO traffic_metrics (location_id, window_start, window_end, vehicle_count, unique_vehicle_count, avg_speed_kmh, max_speed_kmh) VALUES
('LOC-PONTE-LIMOEIRO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '1 minute', 450, 410, 55.5, 120.0),
('LOC-PARQUE-AMORIM',  CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '1 minute', 320, 300, 42.0,  95.0)
ON CONFLICT DO NOTHING;