-- Train
INSERT INTO trains (number,name) VALUES
    ('12124','Deccan Queen Express');

--Stations

INSERT INTO stations (code, name, city) VALUES
    ('PUNE', 'Pune Junction', 'Pune'),
    ('LNL', 'Lonavala', 'Lonavala'),
    ('DR', 'Dadar Central', 'Mumbai'),
    ('CSMT', 'Chhatrapati Shivaji Maharaj Terminus', 'Mumbai');

--users
INSERT INTO users (username, email, password_hash, full_name, role) VALUES
    ('sid27', 'sid@example.com', '$2a$10$dummyhashfornow', 'Siddharth Rao', 'PASSENGER');
--stops
INSERT INTO train_stops (train_id, station_id, stop_order, arrival_time, departure_time, distance_from_source_km) VALUES
    ((SELECT id FROM trains WHERE number = '12124'), (SELECT id FROM stations WHERE code = 'PUNE'), 1, NULL, '07:15:00', 0),
    ((SELECT id FROM trains WHERE number = '12124'), (SELECT id FROM stations WHERE code = 'LNL'),  2, '08:06:00', '08:07:00', 64),
    ((SELECT id FROM trains WHERE number = '12124'), (SELECT id FROM stations WHERE code = 'DR'),   3, '10:03:00', '10:05:00', 183),
    ((SELECT id FROM trains WHERE number = '12124'), (SELECT id FROM stations WHERE code = 'CSMT'), 4, '10:25:00', NULL, 192);

--schedules
INSERT INTO train_schedules (train_id, journey_date, status) VALUES
    ((SELECT id FROM trains WHERE number = '12124'), '2026-12-04', 'SCHEDULED'),
    ((SELECT id FROM trains WHERE number = '12124'), '2026-12-05', 'SCHEDULED');

--coaches
INSERT INTO coaches (train_id, coach_number, coach_type) VALUES
    ((SELECT id FROM trains WHERE number = '12124'), 'C1', 'CC'),
    ((SELECT id FROM trains WHERE number = '12124'), 'D1', '2S');

--seats in c1
INSERT INTO seats (coach_id, seat_number, berth_type) VALUES
    ((SELECT id FROM coaches WHERE coach_number = 'C1' AND train_id = (SELECT id FROM trains WHERE number = '12124')), 1, 'WINDOW'),
    ((SELECT id FROM coaches WHERE coach_number = 'C1' AND train_id = (SELECT id FROM trains WHERE number = '12124')), 2, 'MIDDLE'),
    ((SELECT id FROM coaches WHERE coach_number = 'C1' AND train_id = (SELECT id FROM trains WHERE number = '12124')), 3, 'AISLE'),
    ((SELECT id FROM coaches WHERE coach_number = 'C1' AND train_id = (SELECT id FROM trains WHERE number = '12124')), 4, 'WINDOW');
