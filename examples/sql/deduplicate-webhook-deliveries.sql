-- Record the first delivery of each webhook event in a provider's namespace.
-- Run: sqlite3 :memory: < deduplicate-webhook-deliveries.sql
BEGIN;

CREATE TEMP TABLE webhook_receipts (
    provider          TEXT NOT NULL,
    event_id          TEXT NOT NULL,
    first_received_at TEXT NOT NULL,
    PRIMARY KEY (provider, event_id)
);

-- Courier A sends evt-42 twice. Courier B independently uses the same ID.
INSERT INTO webhook_receipts (provider, event_id, first_received_at)
VALUES
    ('courier-a', 'evt-42', '2026-06-01T10:00:00Z'),
    ('courier-a', 'evt-42', '2026-06-01T10:05:00Z'),
    ('courier-b', 'evt-42', '2026-06-01T10:07:00Z')
ON CONFLICT (provider, event_id) DO NOTHING;

SELECT provider, event_id, first_received_at
FROM webhook_receipts
ORDER BY provider, event_id;

-- Expected: courier-a keeps 10:00 UTC and courier-b keeps 10:07 UTC.
-- Roll back the temporary fixture so the example can run again.
ROLLBACK;
