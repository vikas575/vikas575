-- Find missing version ranges between recorded events for each order.
-- Versions are positive integers and advance by one within an order.
WITH order_events (order_id, version) AS (
    VALUES
        (101, 6), (102, 2), (101, 1), (103, 8),
        (102, 1), (101, 3), (102, 3)
),
neighbors AS (
    SELECT order_id, version,
           LEAD(version) OVER (
               PARTITION BY order_id ORDER BY version
           ) AS next_version
    FROM order_events
)
SELECT order_id,
       version + 1 AS first_missing,
       next_version - 1 AS last_missing
FROM neighbors
WHERE next_version - version > 1
ORDER BY order_id, first_missing;

-- order_id | first_missing | last_missing
--      101 |             2 |            2
--      101 |             4 |            5
-- Order 102 is contiguous. Order 103 has a single observation, so it has
-- no internal gap. Detecting missing prefixes or suffixes requires known bounds.
