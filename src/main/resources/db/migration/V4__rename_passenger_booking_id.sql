ALTER TABLE passengers
    RENAME COLUMN bookings_id TO booking_id;

ALTER TABLE bookings
    ALTER COLUMN status TYPE VARCHAR(20);