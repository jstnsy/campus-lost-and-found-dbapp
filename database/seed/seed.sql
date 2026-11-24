-- Sample data for the Campus Lost-and-Found system (fictional people and items). This file is intended for testing and demonstration purposes.
-- Run schema.sql first. WARNING: this script empties all four tables before inserting.

USE lostfound_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE claims;
TRUNCATE TABLE items;
TRUNCATE TABLE users;
TRUNCATE TABLE campus_locations;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- campus_locations (12) ----------
INSERT INTO campus_locations (building_name, specific_area, location_type) VALUES
('Henry Sy Sr. Hall',        'Library Ground Floor',        'Library'),                  -- 1
('Henry Sy Sr. Hall',        'Main Lobby',                  'Hallway and Lobby'),        -- 2
('Henry Sy Sr. Hall',        '3rd Floor Restroom',          'Restroom'),                 -- 3
('Velasco Hall',             'Room V205',                   'Classroom'),                -- 4
('Velasco Hall',             'Computer Laboratory V310',    'Laboratory'),               -- 5
('Br. Andrew Gonzalez Hall', 'Room A1107',                  'Classroom'),                -- 6
('Br. Andrew Gonzalez Hall', 'Student Services Office',     'Office'),                   -- 7
('Gokongwei Hall',           'Room G301',                   'Classroom'),                -- 8
('Gokongwei Hall',           'Engineering Laboratory G404', 'Laboratory'),               -- 9
('Razon Sports Center',      'Gymnasium',                   'Gym and Sports Facility'),  -- 10
('Agno Food Court',          'Main Dining Area',            'Cafeteria'),                -- 11
('University Quad',          'Central Quad',                'Outdoor Grounds');          -- 12

-- ---------- users (15) ----------
-- 1-3 staff, 4-10 students, 11-13 faculty, 14-15 visitors
INSERT INTO users (first_name, last_name, email, contact_number, role, department) VALUES
('Maria',    'Santos',      'maria.santos@example.com',      '09170000001', 'Lost and Found Staff', 'Administrative Office'), -- 1
('Jose',     'Reyes',       'jose.reyes@example.com',        '09170000002', 'Lost and Found Staff', 'Administrative Office'), -- 2
('Ana',      'Cruz',        'ana.cruz@example.com',          '09170000003', 'Lost and Found Staff', 'Administrative Office'), -- 3
('Juan',     'Dela Cruz',   'juan.delacruz@example.com',     '09170000004', 'Student', 'CCS'),     -- 4
('Patricia', 'Lim',         'patricia.lim@example.com',      '09170000005', 'Student', 'RVRCOB'),  -- 5
('Miguel',   'Torres',      'miguel.torres@example.com',     '09170000006', 'Student', 'GCOE'),    -- 6
('Sofia',    'Garcia',      'sofia.garcia@example.com',      '09170000007', 'Student', 'CLA'),     -- 7
('Carlo',    'Mendoza',     'carlo.mendoza@example.com',     '09170000008', 'Student', 'COS'),     -- 8
('Bianca',   'Ramos',       'bianca.ramos@example.com',      '09170000009', 'Student', 'BAGCED'),  -- 9
('Paolo',    'Villanueva',  'paolo.villanueva@example.com',  '09170000010', 'Student', 'SOE'),     -- 10
('Elena',    'Aquino',      'elena.aquino@example.com',      '09170000011', 'Faculty', 'CCS'),     -- 11
('Roberto',  'Bautista',    'roberto.bautista@example.com',  '09170000012', 'Faculty', 'GCOE'),    -- 12
('Teresa',   'Navarro',     'teresa.navarro@example.com',    '09170000013', 'Faculty', 'CLA'),     -- 13
('Daniel',   'Flores',      'daniel.flores@example.com',     '09170000014', 'Visitor', NULL),      -- 14
('Grace',    'Tan',         'grace.tan@example.com',         NULL,          'Visitor', NULL);      -- 15

-- ---------- items (20) ----------
-- Status follows the claims below: Claimed = has an Approved claim, Pending = has a
-- Pending claim, Unclaimed = no Approved/Pending claim, Disposed = set by staff.
INSERT INTO items (item_name, description, category, location_id, date_found, found_by, item_status) VALUES
('Black Laptop Bag',        'Black backpack with a laptop sleeve and a CCS keychain',   'Bags',                 5,  '2026-08-04',  4, 'Claimed'),   -- 1
('Student ID',              'DLSU student ID card in a clear holder',                   'IDs and Cards',        1,  '2026-08-10',  1, 'Claimed'),   -- 2
('Blue Water Bottle',       'Blue insulated bottle with stickers',                      'Water Bottles',        11, '2026-08-18',  2, 'Unclaimed'), -- 3
('Scientific Calculator',   'Casio scientific calculator, name scratched off the back', 'Electronics',          4,  '2026-08-25', 11, 'Claimed'),   -- 4
('Car Keys with Lanyard',   'Two keys on a green lanyard',                              'Keys',                 12, '2026-09-02',  3, 'Claimed'),   -- 5
('Brown Leather Wallet',    'Brown wallet with several cards inside',                   'Wallets',              2,  '2026-09-07',  1, 'Pending'),   -- 6
('Wireless Earbuds',        'White earbuds in a charging case',                         'Electronics',          6,  '2026-09-14',  5, 'Unclaimed'), -- 7
('Folding Umbrella',        'Black folding umbrella',                                   'Accessories',          8,  '2026-09-21',  2, 'Claimed'),   -- 8
('Gray Hoodie',             'Gray pullover hoodie, size M',                             'Clothing',             10, '2026-10-01',  3, 'Claimed'),   -- 9
('Calculus Textbook',       'Calculus textbook with highlighted pages',                 'Books and Stationery', 4,  '2026-10-06',  1, 'Pending'),   -- 10
('Prescription Glasses',    'Black-framed glasses in a blue case',                      'Accessories',          1,  '2026-10-13', 12, 'Pending'),   -- 11
('Laptop Charger',          '65W USB-C charger with a white cable',                     'Electronics',          9,  '2026-10-20',  2, 'Pending'),   -- 12
('Red Backpack',            'Red backpack with a water bottle pocket',                  'Bags',                 11, '2026-10-27',  3, 'Unclaimed'), -- 13
('Keychain Set',            'Three keys with a Doraemon keychain',                      'Keys',                 12, '2026-11-02',  1, 'Unclaimed'), -- 14
('Old Water Bottle',        'Dented steel bottle, unclaimed for months',                'Water Bottles',        3,  '2026-08-08',  2, 'Disposed'),  -- 15
('Torn Umbrella',           'Broken umbrella with bent ribs',                           'Accessories',          7,  '2026-08-14',  1, 'Disposed'),  -- 16
('Notebook Set',            'Three spiral notebooks with a rubber band',                'Books and Stationery', 6,  '2026-11-05', 14, 'Unclaimed'), -- 17
('Stainless Steel Tumbler', 'Silver tumbler with a black lid',                          'Water Bottles',        10, '2026-11-09',  2, 'Unclaimed'), -- 18
('Power Bank',              '10000 mAh power bank, black',                              'Electronics',          5,  '2026-11-12',  1, 'Unclaimed'), -- 19
('Denim Jacket',            'Light blue denim jacket',                                  'Clothing',             2,  '2026-11-16',  3, 'Unclaimed'); -- 20

-- ---------- claims (14) ----------
-- Pending claims have NULL processed_by/processed_date (required by the CHECK rule).
INSERT INTO claims (item_id, claimant_id, claim_date, claim_status, claim_reason, processed_by, processed_date) VALUES
(1,  6,  '2026-08-05', 'Approved', 'It is my bag; the laptop sleeve has my name label.',          1, '2026-08-06'), -- 1
(2,  7,  '2026-08-11', 'Approved', 'My student ID; I can state the ID number.',                   2, '2026-08-12'), -- 2
(4,  8,  '2026-08-26', 'Rejected', 'I think it is my calculator but could not describe it.',      1, '2026-08-27'), -- 3
(4,  9,  '2026-08-28', 'Approved', 'My calculator; I identified the model and cover scratches.',  3, '2026-09-01'), -- 4 (filed Aug, processed Sep)
(5,  13, '2026-09-03', 'Approved', 'The keys are mine; they open my car and the lanyard is mine.', 2, '2026-09-04'), -- 5
(6,  10, '2026-09-08', 'Pending',  'Lost my wallet at the lobby; waiting for verification.',      NULL, NULL),     -- 6
(6,  14, '2026-09-09', 'Rejected', 'Said the wallet was mine but gave the wrong contents.',       1, '2026-09-12'), -- 7
(7,  4,  '2026-09-15', 'Rejected', 'Claimed the earbuds but the case color did not match.',       3, '2026-09-18'), -- 8
(8,  15, '2026-09-22', 'Approved', 'My umbrella; I described the handle.',                        1, '2026-09-23'), -- 9
(9,  5,  '2026-10-02', 'Approved', 'My hoodie; I described the tag and a stain on the sleeve.',   2, '2026-10-05'), -- 10
(10, 6,  '2026-10-07', 'Pending',  'My textbook, with my notes inside.',                          NULL, NULL),     -- 11
(11, 7,  '2026-10-14', 'Rejected', 'Claimed the glasses but did not know the prescription.',      3, '2026-10-16'), -- 12
(11, 10, '2026-10-15', 'Pending',  'These are my glasses; I can show my prescription.',           NULL, NULL),     -- 13
(12, 13, '2026-10-21', 'Pending',  'My charger, left after a lab session.',                       NULL, NULL);     -- 14