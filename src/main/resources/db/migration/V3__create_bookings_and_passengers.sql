CREATE TABLE bookings(
    id BIGSERIAL PRIMARY KEY,
    pnr VARCHAR(10) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id),
    train_schedule_id BIGINT NOT NULL REFERENCES train_schedules(id),
    from_station_id BIGINT NOT NULL REFERENCES stations(id),
    to_station_id BIGINT NOT NULL REFERENCES stations(id),
    from_stop_order INT NOT NULL,
    to_stop_order INT NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'CONFIRMED',
    total_fare NUMERIC(10,2) NOT NULL ,
    refund_amount NUMERIC(10,2) NOT NULL DEFAULT 0,
    booked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at TIMESTAMP,
    CHECK (from_stop_order < to_stop_order)
);

CREATE TABLE passengers(
    id BIGSERIAL PRIMARY KEY,
    bookings_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    seat_id BIGINT NOT NULL REFERENCES seats(id),
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(10) NOT NULL
);

CREATE INDEX idx_bookings_schedule_status
    ON bookings(train_schedule_id, status);