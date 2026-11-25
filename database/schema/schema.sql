-- Campus Lost-and-Found and Claim Management System
-- Run this file to (re)create all tables.

USE lostfound_db;

-- Drop in reverse dependency order so foreign keys don't block the drops
DROP TABLE IF EXISTS claims;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS campus_locations;

CREATE TABLE campus_locations (
    location_id   INT AUTO_INCREMENT PRIMARY KEY,
    building_name VARCHAR(100) NOT NULL,
    specific_area VARCHAR(100) NOT NULL,
    location_type ENUM('Classroom', 'Laboratory', 'Library', 'Cafeteria', 'Office',
                       'Gym and Sports Facility', 'Hallway and Lobby', 'Restroom',
                       'Outdoor Grounds', 'Other') NOT NULL,
    CONSTRAINT uq_location UNIQUE (building_name, specific_area)
);

CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    id_number      VARCHAR(8)   NULL,
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL,
    contact_number VARCHAR(20)  NULL,
    role           ENUM('Student', 'Faculty', 'Visitor', 'Lost and Found Staff') NOT NULL,
    department     ENUM('BAGCED', 'CCS', 'CLA', 'COS', 'GCOE', 'RVRCOB', 'SOE', 'TDSOL', 'SHS',
                        'Administrative Office', 'Other') NULL,
    CONSTRAINT uq_user_email UNIQUE (email),
    CONSTRAINT uq_user_id_number UNIQUE (id_number),
    -- DLSU ID: 3-digit batch + 5 digits, e.g. 12345926
    CONSTRAINT chk_user_id_format CHECK (id_number IS NULL OR id_number REGEXP '^[0-9]{8}$'),
    -- Visitors have no ID number; everyone else must have one
    CONSTRAINT chk_user_id_role CHECK (
        (role = 'Visitor' AND id_number IS NULL)
        OR (role <> 'Visitor' AND id_number IS NOT NULL)
    )
);

CREATE TABLE items (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    item_name   VARCHAR(100) NOT NULL,
    description TEXT NULL,
    category    ENUM('Electronics', 'Bags', 'Clothing', 'IDs and Cards', 'Wallets', 'Keys',
                     'Books and Stationery', 'Water Bottles', 'Accessories', 'Other') NOT NULL,
    location_id INT  NOT NULL,
    date_found  DATE NOT NULL,
    found_by    INT  NOT NULL,
    item_status ENUM('Unclaimed', 'Pending', 'Claimed', 'Disposed') NOT NULL DEFAULT 'Unclaimed',
    CONSTRAINT fk_item_location FOREIGN KEY (location_id) REFERENCES campus_locations (location_id),
    CONSTRAINT fk_item_found_by FOREIGN KEY (found_by)    REFERENCES users (user_id)
);

CREATE TABLE claims (
    claim_id       INT AUTO_INCREMENT PRIMARY KEY,
    item_id        INT  NOT NULL,
    claimant_id    INT  NOT NULL,
    claim_date     DATE NOT NULL,
    claim_status   ENUM('Pending', 'Approved', 'Rejected') NOT NULL DEFAULT 'Pending',
    claim_reason   TEXT NOT NULL,
    processed_by   INT  NULL,
    processed_date DATE NULL,
    CONSTRAINT fk_claim_item      FOREIGN KEY (item_id)      REFERENCES items (item_id),
    CONSTRAINT fk_claim_claimant  FOREIGN KEY (claimant_id)  REFERENCES users (user_id),
    CONSTRAINT fk_claim_processor FOREIGN KEY (processed_by) REFERENCES users (user_id),
    -- Pending claims have no decision yet; decided claims must record who and when
    CONSTRAINT chk_claim_processing CHECK (
        (claim_status = 'Pending' AND processed_by IS NULL AND processed_date IS NULL)
        OR
        (claim_status IN ('Approved', 'Rejected') AND processed_by IS NOT NULL AND processed_date IS NOT NULL)
    ),
    CONSTRAINT chk_claim_dates CHECK (processed_date IS NULL OR processed_date >= claim_date)
);