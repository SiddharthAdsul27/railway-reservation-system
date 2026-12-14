-- Add 30 days of future schedules for train 12124
INSERT INTO train_schedules (train_id, journey_date, status)
SELECT t.id, CURRENT_DATE + gs.day_offset, 'SCHEDULED'
FROM trains t
CROSS JOIN generate_series(1, 30) AS gs(day_offset)
WHERE t.number = '12124'
ON CONFLICT (train_id, journey_date) DO NOTHING;

-- Expand coach C1 (CC) from 4 seats to 20 seats
INSERT INTO seats (coach_id, seat_number, berth_type)
SELECT c.id,
       gs.seat_num,
       CASE (gs.seat_num - 1) % 3
           WHEN 0 THEN 'WINDOW'
           WHEN 1 THEN 'MIDDLE'
           ELSE 'AISLE'
       END
FROM coaches c
JOIN trains t ON c.train_id = t.id
CROSS JOIN generate_series(5, 20) AS gs(seat_num)
WHERE t.number = '12124'
  AND c.coach_number = 'C1'
ON CONFLICT (coach_id, seat_number) DO NOTHING;

-- Seed 20 seats for coach D1 (2S), which previously had none
INSERT INTO seats (coach_id, seat_number, berth_type)
SELECT c.id,
       gs.seat_num,
       CASE (gs.seat_num - 1) % 3
           WHEN 0 THEN 'WINDOW'
           WHEN 1 THEN 'MIDDLE'
           ELSE 'AISLE'
       END
FROM coaches c
JOIN trains t ON c.train_id = t.id
CROSS JOIN generate_series(1, 20) AS gs(seat_num)
WHERE t.number = '12124'
  AND c.coach_number = 'D1'
ON CONFLICT (coach_id, seat_number) DO NOTHING;