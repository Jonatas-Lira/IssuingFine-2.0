CREATE DATABASE trajectory_db;
CREATE DATABASE alert_db;

CREATE USER trajectory_user WITH ENCRYPTED PASSWORD 'traj_pass';
CREATE USER alert_user WITH ENCRYPTED PASSWORD 'alert_pass';

\c trajectory_db;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
GRANT ALL ON SCHEMA public TO trajectory_user;
CREATE TABLE IF NOT EXISTS vehicle_passages (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    license_plate VARCHAR(10)  NOT NULL,
    camera_id     VARCHAR(50)  NOT NULL,
    location_id   VARCHAR(50)  NOT NULL,
    speed_kmh     DOUBLE PRECISION,
    latitude      DOUBLE PRECISION,
    longitude     DOUBLE PRECISION,
    photo_url     TEXT,
    detected_at   TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_plate_detected    ON vehicle_passages(license_plate, detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_location_detected ON vehicle_passages(location_id, detected_at DESC);

GRANT ALL PRIVILEGES ON DATABASE trajectory_db TO trajectory_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO trajectory_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO trajectory_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO trajectory_user;

\c alert_db;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

GRANT ALL ON SCHEMA public TO alert_user;

CREATE TABLE IF NOT EXISTS owners (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(255),
    email       VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS vehicles (
    license_plate VARCHAR(20) PRIMARY KEY,
    owner_id      INT REFERENCES owners(id),
    model         VARCHAR(100),
    color         VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS infractions (
    id                 UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    license_plate      VARCHAR(20),
    camera_id          VARCHAR(50),
    location_id        VARCHAR(100),
    detected_speed_kmh DOUBLE PRECISION,
    speed_limit_kmh    DOUBLE PRECISION,
    photo_url          VARCHAR(255),
    occurred_at        TIMESTAMP,
    status             VARCHAR(50),
    owner_email        VARCHAR(255),
    notified_at        TIMESTAMP,
    created_at         TIMESTAMP DEFAULT NOW()
);

GRANT ALL PRIVILEGES ON DATABASE alert_db TO alert_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO alert_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO alert_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO alert_user;

INSERT INTO owners (id, name, email) VALUES
(1, 'Jônatas Trindade', 'jonatas.teste@mailtrap.io'),
(2, 'Cidadão Fictício', 'cidadao@mailtrap.io')
ON CONFLICT (id) DO NOTHING;

INSERT INTO vehicles (license_plate, owner_id, model, color) VALUES
('ABC-1234', 1, 'Honda Civic',     'Prata'),
('BCA-1234', 2, 'Toyota Corolla',  'Preto')
ON CONFLICT (license_plate) DO NOTHING;