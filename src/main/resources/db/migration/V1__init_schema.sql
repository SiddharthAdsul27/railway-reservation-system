CREATE TABLE stations(
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL
);

CREATE TABLE trains(
    id BIGSERIAL PRIMARY KEY,
    number VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE users(
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'PASSENGER'
);

CREATE TABLE train_stops(
    id BIGSERIAL PRIMARY KEY,
    train_id BIGINT NOT NULL REFERENCES trains(id),
    station_id BIGINT NOT NULL REFERENCES stations(id),
    stop_order INT NOT NULL,
    arrival_time TIME,
    departure_time TIME,
    distance_from_source_km INT NOT NULL,
    UNIQUE (train_id, stop_order),
    UNIQUE (train_id, station_id)
);

CREATE TABLE train_schedules (
    id BIGSERIAL PRIMARY KEY,
    train_id BIGINT NOT NULL REFERENCES trains(id),
    journey_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    UNIQUE (train_id, journey_date)
);

CREATE TABLE coaches (
    id BIGSERIAL PRIMARY KEY,
    train_id BIGINT NOT NULL REFERENCES trains(id),
    coach_number VARCHAR(10) NOT NULL,
    coach_type VARCHAR(20) NOT NULL,
    UNIQUE (train_id, coach_number)
);

CREATE TABLE seats (
    id BIGSERIAL PRIMARY KEY,
    coach_id BIGINT NOT NULL REFERENCES coaches(id),
    seat_number INT NOT NULL,
    berth_type VARCHAR(20) NOT NULL,
    UNIQUE (coach_id, seat_number)
);