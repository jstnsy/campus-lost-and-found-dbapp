-- Claims Report: claims filed in a given year and month (by claim_date, NOT processed_date),
-- with counts per claim status and per claimant role. Each claim is counted once.
-- Change the two values below to test. In the Java code they become ? parameters.

USE lostfound_db;

SET @report_year  = 2026;
SET @report_month = 9;

-- 1. The report: one row of counts (zeros when nothing was filed in the period)
SELECT COUNT(*)                                       AS total_claims,
       COALESCE(SUM(c.claim_status = 'Pending'),  0)  AS pending,
       COALESCE(SUM(c.claim_status = 'Approved'), 0)  AS approved,
       COALESCE(SUM(c.claim_status = 'Rejected'), 0)  AS rejected,
       COALESCE(SUM(u.role = 'Student'), 0)           AS students,
       COALESCE(SUM(u.role = 'Faculty'), 0)           AS faculty,
       COALESCE(SUM(u.role = 'Visitor'), 0)           AS visitors
FROM claims c
JOIN users u ON u.user_id = c.claimant_id
WHERE YEAR(c.claim_date)  = @report_year
  AND MONTH(c.claim_date) = @report_month;

-- 2. Consistency check: claims filed by someone who is not a Student, Faculty or Visitor.
--    Should return no rows.
SELECT c.claim_id, u.role
FROM claims c
JOIN users u ON u.user_id = c.claimant_id
WHERE u.role NOT IN ('Student', 'Faculty', 'Visitor');