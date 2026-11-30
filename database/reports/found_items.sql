-- Found Items Report: items found in a given year and month (by date_found),
-- with the total, a breakdown by category, and a breakdown by campus building.
-- Change the two values below to test. In the Java code they become ? parameters.

USE lostfound_db;

SET @report_year  = 2026;
SET @report_month = 10;

-- 1. Total found in the period
SELECT COUNT(*) AS total_found
FROM items
WHERE YEAR(date_found) = @report_year
  AND MONTH(date_found) = @report_month;

-- 2. By category
SELECT category, COUNT(*) AS found
FROM items
WHERE YEAR(date_found) = @report_year
  AND MONTH(date_found) = @report_month
GROUP BY category
ORDER BY found DESC, category;

-- 3. By building (joins items to campus_locations)
SELECT l.building_name, COUNT(*) AS found
FROM items i
JOIN campus_locations l ON l.location_id = i.location_id
WHERE YEAR(i.date_found) = @report_year
  AND MONTH(i.date_found) = @report_month
GROUP BY l.building_name
ORDER BY found DESC, l.building_name;