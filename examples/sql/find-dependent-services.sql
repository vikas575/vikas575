-- If inventory goes offline, which other services depend on it?
-- Each dependency row names the caller first and the service it needs second.
WITH RECURSIVE
dependencies (caller, needs) AS (
    VALUES ('checkout', 'inventory'),
           ('catalog',  'inventory'),
           ('storefront', 'checkout'),
           ('storefront', 'catalog'),
           ('analytics', 'billing')
),
outage (service) AS (VALUES ('inventory')),
affected (service) AS (
    SELECT service FROM outage
    UNION
    SELECT d.caller
    FROM dependencies AS d
    JOIN affected AS a ON d.needs = a.service
)
SELECT service
FROM affected
WHERE service <> (SELECT service FROM outage)
ORDER BY service;

-- Expected rows: catalog, checkout, storefront.
-- Storefront depends on inventory through two paths. UNION keeps one row
-- per service, so each is visited once even when the graph contains a cycle.
