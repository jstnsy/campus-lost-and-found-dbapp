-- Sample data for the Campus Lost-and-Found system (fictional people and items).
-- Locations follow the DLSU Manila campus. Run schema.sql first.
-- WARNING: this script empties all four tables before inserting.

USE lostfound_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE claims;
TRUNCATE TABLE items;
TRUNCATE TABLE users;
TRUNCATE TABLE campus_locations;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- campus_locations (28) ----------
INSERT INTO campus_locations (building_name, specific_area, location_type) VALUES
('Henry Sy Sr. Hall',                'Corazon Aquino Democratic Space (CADS), 1st Floor',          'Outdoor Grounds'),       -- 1
('Henry Sy Sr. Hall',                'Learning Commons, 5th Floor',                                'Library'),                 -- 2
('Henry Sy Sr. Hall',                'Periodicals Collection, 9th Floor',                          'Library'),                 -- 3
('Henry Sy Sr. Hall',                'Office of University Registrar, 2nd Floor',                  'Office'),                  -- 4
('Henry Sy Sr. Hall',                'Yuchengco Bridge, 5th Floor',                                'Hallway and Lobby'),       -- 5
('Velasco Hall',                     'Network Laboratory, 3rd Floor',                              'Laboratory'),              -- 6
('Velasco Hall',                     'Student Discipline Formation Office, 1st Floor',             'Office'),                  -- 7
('Gokongwei Hall',                   'Br. Rafael Donato FSC Study Hall, 1st Floor',                'Other'),                   -- 8
('Gokongwei Hall',                   'CCS Computer Laboratories, 3rd Floor',                       'Laboratory'),              -- 9
('St. Joseph Hall',                  'Rosario D. Jose Science Lecture Hall, 5th Floor',            'Classroom'),               -- 10
('St. Joseph Hall',                  'General Chemistry Laboratories, 3rd Floor',                  'Laboratory'),              -- 11
('Br. Andrew Gonzalez Hall',         'Lecture Room, 14th Floor',                                   'Classroom'),               -- 12
('Br. Andrew Gonzalez Hall',         'Canteen / Kitchen City, 6th Floor',                          'Cafeteria'),               -- 13
('Br. Andrew Gonzalez Hall',         'Information Desk, 1st Floor',                                'Hallway and Lobby'),       -- 14
('Enrique M. Razon Sports Center',   'Swimming Pool, 1st Floor',                                   'Gym and Sports Facility'), -- 15
('Enrique M. Razon Sports Center',   'Basketball and Volleyball Court, 9th Floor',                 'Gym and Sports Facility'), -- 16
('Enrique M. Razon Sports Center',   'Classrooms, 7th Floor',                                      'Classroom'),               -- 17
('Br. Alphonsus Bloemen Hall',       'Food Stalls, 1st Floor',                                     'Cafeteria'),               -- 18
('M Lhuillier Botanical Gardens',    'Marian Quadrangle',                                          'Outdoor Grounds'),         -- 19
('M Lhuillier Botanical Gardens',    'Amphitheatre',                                               'Outdoor Grounds'),         -- 20
('Br. Gabriel Connon Hall',          'Office of Student Affairs, 3rd Floor',                       'Office'),                  -- 21
('Don Enrique T. Yuchengco Hall',    'Teresa G. Yuchengco Auditorium (TYA), 7th Floor',            'Other'),                   -- 22
('St. La Salle Hall',                'Pablo Nicolas Auditorium, 3rd Floor',                        'Other'),                   -- 23
('Faculty Center',                   'Accountancy Department, 1st Floor',                          'Office'),                  -- 24
('William Hall',                     'William Shaw Little Theater, 1st Floor',                     'Other'),                   -- 25
('St. Miguel Hall',                  'Desktop Laboratory, 2nd Floor',                              'Laboratory'),              -- 26
('Science and Technology Research Center (STRC)', 'Mathematics and Statistics Computing Laboratory, 3rd Floor', 'Laboratory'), -- 27
('Br. John Celba Hall',              'Conference Rooms, 2nd Floor',                                'Office');                  -- 28

-- ---------- users (17) ----------
-- id_number: DLSU ID (3-digit batch + 5 digits); Visitors have none.
-- 1-3 staff, 4-10 and 16-17 students, 11-13 faculty, 14-15 visitors
INSERT INTO users (id_number, first_name, last_name, email, contact_number, role, department) VALUES
('11500412', 'Maria',    'Santos',     'maria.santos@example.com',      '09170000001', 'Lost and Found Staff', 'Administrative Office'), -- 1
('11800237', 'Jose',     'Reyes',      'jose.reyes@example.com',        '09170000002', 'Lost and Found Staff', 'Administrative Office'), -- 2
('12000859', 'Ana',      'Cruz',       'ana.cruz@example.com',          '09170000003', 'Lost and Found Staff', 'Administrative Office'), -- 3
('12412345', 'Juan',     'Dela Cruz',  'juan.delacruz@example.com',     '09170000004', 'Student', 'CCS'),     -- 4
('12356871', 'Patricia', 'Lim',        'patricia.lim@example.com',      '09170000005', 'Student', 'RVRCOB'),  -- 5
('12294016', 'Miguel',   'Torres',     'miguel.torres@example.com',     '09170000006', 'Student', 'GCOE'),    -- 6
('12517293', 'Sofia',    'Garcia',     'sofia.garcia@example.com',      '09170000007', 'Student', 'CLA'),     -- 7
('12183652', 'Carlo',    'Mendoza',    'carlo.mendoza@example.com',     '09170000008', 'Student', 'COS'),     -- 8
('12461827', 'Bianca',   'Ramos',      'bianca.ramos@example.com',      '09170000009', 'Student', 'BAGCED'),  -- 9
('12638405', 'Paolo',    'Villanueva', 'paolo.villanueva@example.com',  '09170000010', 'Student', 'SOE'),     -- 10
('11924731', 'Elena',    'Aquino',     'elena.aquino@example.com',      '09170000011', 'Faculty', 'CCS'),     -- 11
('11731586', 'Roberto',  'Bautista',   'roberto.bautista@example.com',  '09170000012', 'Faculty', 'GCOE'),    -- 12
('11846029', 'Teresa',   'Navarro',    'teresa.navarro@example.com',    '09170000013', 'Faculty', 'CLA'),     -- 13
(NULL,       'Daniel',   'Flores',     'daniel.flores@example.com',     '09170000014', 'Visitor', NULL),      -- 14
(NULL,       'Grace',    'Tan',        'grace.tan@example.com',         NULL,          'Visitor', NULL),      -- 15
('12598731', 'Isabel',   'Castillo',   'isabel.castillo@example.com',   '09170000016', 'Student', 'SHS'),     -- 16
('12439562', 'Rafael',   'Ocampo',     'rafael.ocampo@example.com',     '09170000017', 'Student', 'TDSOL');   -- 17

-- ---------- items (20) ----------
-- Status follows the claims below: Claimed = has an Approved claim, Pending = has a
-- Pending claim, Unclaimed = no Approved/Pending claim, Disposed = set by staff.
INSERT INTO items (item_name, description, category, location_id, date_found, found_by, item_status) VALUES
('Black Laptop Bag',        'Black backpack with a laptop sleeve and a CCS keychain',   'Bags',                 6,  '2026-08-04',  4, 'Claimed'),   -- 1
('Student ID',              'DLSU student ID card in a clear holder',                   'IDs and Cards',        2,  '2026-08-10',  1, 'Claimed'),   -- 2
('Blue Water Bottle',       'Blue insulated bottle with stickers',                      'Water Bottles',        18, '2026-08-18',  2, 'Unclaimed'), -- 3
('Scientific Calculator',   'Casio scientific calculator, name scratched off the back', 'Electronics',          10, '2026-08-25', 11, 'Claimed'),   -- 4
('Car Keys with Lanyard',   'Two keys on a green lanyard',                              'Keys',                 19, '2026-09-02',  3, 'Claimed'),   -- 5
('Brown Leather Wallet',    'Brown wallet with several cards inside',                   'Wallets',              1,  '2026-09-07',  1, 'Pending'),   -- 6
('Wireless Earbuds',        'White earbuds in a charging case',                         'Electronics',          12, '2026-09-14',  5, 'Unclaimed'), -- 7
('Folding Umbrella',        'Black folding umbrella',                                   'Accessories',          8,  '2026-09-21',  2, 'Claimed'),   -- 8
('Gray Hoodie',             'Gray pullover hoodie, size M',                             'Clothing',             16, '2026-10-01',  3, 'Claimed'),   -- 9
('Calculus Textbook',       'Calculus textbook with highlighted pages',                 'Books and Stationery', 3,  '2026-10-06',  1, 'Pending'),   -- 10
('Prescription Glasses',    'Black-framed glasses in a blue case',                      'Accessories',          2,  '2026-10-13', 12, 'Pending'),   -- 11
('Laptop Charger',          '65W USB-C charger with a white cable',                     'Electronics',          9,  '2026-10-20',  2, 'Pending'),   -- 12
('Red Backpack',            'Red backpack with a water bottle pocket',                  'Bags',                 13, '2026-10-27',  3, 'Unclaimed'), -- 13
('Keychain Set',            'Three keys with a Doraemon keychain',                      'Keys',                 20, '2026-11-02',  1, 'Unclaimed'), -- 14
('Old Water Bottle',        'Dented steel bottle, unclaimed for months',                'Water Bottles',        5,  '2026-08-08',  2, 'Disposed'),  -- 15
('Torn Umbrella',           'Broken umbrella with bent ribs',                           'Accessories',          21, '2026-08-14',  1, 'Disposed'),  -- 16
('Notebook Set',            'Three spiral notebooks with a rubber band',                'Books and Stationery', 17, '2026-11-05', 14, 'Unclaimed'), -- 17
('Stainless Steel Tumbler', 'Silver tumbler with a black lid',                          'Water Bottles',        15, '2026-11-09',  2, 'Unclaimed'), -- 18
('Power Bank',              '10000 mAh power bank, black',                              'Electronics',          6,  '2026-11-12',  1, 'Unclaimed'), -- 19
('Denim Jacket',            'Light blue denim jacket',                                  'Clothing',             22, '2026-11-16',  3, 'Unclaimed'); -- 20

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