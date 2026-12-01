-- Fetch the latest tracking event for each shipment. All timestamps are UTC.
-- When two events share a timestamp, the larger unique event_id wins.
WITH tracking_events (shipment_id, event_id, occurred_at, status) AS (
    VALUES
        ('S1', 12, '2026-06-01 10:00:00', 'delivered'),
        ('S2', 21, '2026-06-01 08:00:00', 'dispatched'),
        ('S1', 11, '2026-06-01 10:00:00', 'out_for_delivery'),
        ('S1', 13, '2026-06-01 09:00:00', 'in_transit')
),
ranked_events AS (
    SELECT
        shipment_id, event_id, occurred_at, status,
        ROW_NUMBER() OVER (
            PARTITION BY shipment_id
            ORDER BY occurred_at DESC, event_id DESC
        ) AS position_in_shipment
    FROM tracking_events
)
SELECT shipment_id, event_id, occurred_at, status
FROM ranked_events
WHERE position_in_shipment = 1
ORDER BY shipment_id;

-- Expected: S1 / 12 / delivered and S2 / 21 / dispatched.
-- Event 13 was recorded with a higher ID, but it happened before event 12.
