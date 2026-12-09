-- Fetch the next two orders in a newest-first feed using the previous page's last row.
-- Run: sqlite3 :memory: < paginate-orders-by-cursor.sql
-- Assume a unique order_id and a non-null, immutable creation time in UTC.
WITH orders (order_id, created_at) AS (
    VALUES
        (104, '2026-06-01T10:00:00Z'),
        (102, '2026-06-01T09:57:00Z'),
        (106, '2026-06-01T10:00:00Z'),
        (103, '2026-06-01T09:58:00Z'),
        (105, '2026-06-01T10:00:00Z')
)
SELECT order_id, created_at
FROM orders
WHERE (created_at, order_id) < ('2026-06-01T10:00:00Z', 105)
ORDER BY created_at DESC, order_id DESC
LIMIT 2;

-- The first page (omit WHERE) contains 106 and 105. Its cursor is the timestamp
-- and ID of order 105. The next page contains 104 and 103, even though order 104
-- shares the cursor's timestamp. Using order 103 as the next cursor returns 102.
-- In an API, bind both cursor values as parameters.
