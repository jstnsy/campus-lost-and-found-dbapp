-- Recovery Rate Report: for items found in a given year (by date_found), the number of
-- Claimed, Pending, Unclaimed and Disposed items and the recovery rate, per category.
-- Recovery rate = items with an Approved claim / total items found * 100.
-- Change the value below to test. In the Java code it becomes a ? parameter.

USE lostfound_db;

SET @report_year = 2026;

-- 1. Per category (categories with no items found are not listed)
SELECT i.category,
       COUNT(*)                          AS total_found,
       SUM(i.item_status = 'Claimed')    AS claimed,
       SUM(i.item_status = 'Pending')    AS pending,
       SUM(i.item_status = 'Unclaimed')  AS unclaimed,
       SUM(i.item_status = 'Disposed')   AS disposed,
       COUNT(a.item_id)                  AS approved_items,
       ROUND(100 * COUNT(a.item_id) / COUNT(*), 2) AS recovery_rate
FROM items i
LEFT JOIN (SELECT DISTINCT item_id FROM claims WHERE claim_status = 'Approved') a
       ON a.item_id = i.item_id
WHERE YEAR(i.date_found) = @report_year
GROUP BY i.category
ORDER BY recovery_rate DESC, CAST(i.category AS CHAR);

-- 2. Overall (rate is NULL when no items were found that year)
SELECT COUNT(*)                          AS total_found,
       SUM(i.item_status = 'Claimed')    AS claimed,
       SUM(i.item_status = 'Pending')    AS pending,
       SUM(i.item_status = 'Unclaimed')  AS unclaimed,
       SUM(i.item_status = 'Disposed')   AS disposed,
       COUNT(a.item_id)                  AS approved_items,
       ROUND(100 * COUNT(a.item_id) / NULLIF(COUNT(*), 0), 2) AS recovery_rate
FROM items i
LEFT JOIN (SELECT DISTINCT item_id FROM claims WHERE claim_status = 'Approved') a
       ON a.item_id = i.item_id
WHERE YEAR(i.date_found) = @report_year;

-- 3. Consistency check: items whose status disagrees with their claims. Should return no rows.
SELECT i.item_id, i.item_name, i.item_status
FROM items i
LEFT JOIN (SELECT DISTINCT item_id FROM claims WHERE claim_status = 'Approved') a
       ON a.item_id = i.item_id
WHERE (i.item_status = 'Claimed') <> (a.item_id IS NOT NULL);