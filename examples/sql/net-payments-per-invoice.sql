-- How much cash has each invoice collected after refunds? All amounts are in paise.
-- Each payment or refund is a separate transaction, even when two amounts match.
WITH invoices (invoice_id) AS (
    VALUES (101), (102), (103)
),
payments (invoice_id, amount_paise) AS (
    VALUES (101, 6000), (101, 6000), (102, 2400)
),
refunds (invoice_id, amount_paise) AS (
    VALUES (101, 1000), (101, 500)
),
-- Joining the raw rows for invoice 101 would pair each payment with both refunds.
-- Sum each set first so each subsequent join has at most one match per invoice.
payment_totals AS (
    SELECT invoice_id, SUM(amount_paise) AS paid_paise
    FROM payments
    GROUP BY invoice_id
),
refund_totals AS (
    SELECT invoice_id, SUM(amount_paise) AS refunded_paise
    FROM refunds
    GROUP BY invoice_id
)
SELECT
    i.invoice_id,
    COALESCE(p.paid_paise, 0) AS paid_paise,
    COALESCE(r.refunded_paise, 0) AS refunded_paise,
    COALESCE(p.paid_paise, 0) - COALESCE(r.refunded_paise, 0) AS net_paise
FROM invoices AS i
LEFT JOIN payment_totals AS p ON p.invoice_id = i.invoice_id
LEFT JOIN refund_totals AS r ON r.invoice_id = i.invoice_id
ORDER BY i.invoice_id;

-- invoice_id | paid_paise | refunded_paise | net_paise
--        101 |      12000 |           1500 |     10500
--        102 |       2400 |              0 |      2400
--        103 |          0 |              0 |         0
