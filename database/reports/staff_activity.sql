-- Staff Activity Report: claims processed per Lost and Found Staff member
-- for a given year and month, based on processed_date (NOT claim_date).

USE lostfound_db;

SET @report_year  = 2026;
SET @report_month = 9;

SELECT u.user_id,
       CONCAT(u.first_name, ' ', u.last_name)       AS staff_name,
       COALESCE(SUM(c.claim_status = 'Approved'), 0) AS approved,
       COALESCE(SUM(c.claim_status = 'Rejected'), 0) AS rejected,
       COUNT(c.claim_id)                             AS total_processed
FROM users u
LEFT JOIN claims c
       ON c.processed_by = u.user_id
      AND YEAR(c.processed_date)  = @report_year
      AND MONTH(c.processed_date) = @report_month
WHERE u.role = 'Lost and Found Staff'
GROUP BY u.user_id, u.first_name, u.last_name
ORDER BY total_processed DESC, u.last_name;