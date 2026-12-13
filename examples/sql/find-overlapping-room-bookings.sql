-- Which reservations double-book a room?
-- Times below are on the same day, in minutes after midnight.
-- Each booking has a unique ID and ends after it starts.
WITH bookings (room_id, booking_id, start_minute, end_minute) AS (
    VALUES
        ('A', 101, 540, 600),  -- 09:00 to 10:00
        ('A', 102, 570, 630),  -- 09:30 to 10:30
        ('A', 103, 600, 660),  -- 10:00 to 11:00
        ('B', 201, 540, 600)   -- Same time as 101, different room
)
SELECT a.room_id, a.booking_id AS first_booking, b.booking_id AS second_booking
FROM bookings AS a
JOIN bookings AS b
    ON a.room_id = b.room_id
    AND a.booking_id < b.booking_id  -- Return each pair once.
    AND a.start_minute < b.end_minute
    AND b.start_minute < a.end_minute
ORDER BY a.room_id, a.booking_id, b.booking_id;

-- Expected conflicts in room A: (101, 102) and (102, 103).
-- Booking 103 can start the minute 101 ends because the end is exclusive.
