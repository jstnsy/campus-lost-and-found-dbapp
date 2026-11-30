# Campus Lost-and-Found and Claim Management System

A MySQL-based Java desktop application for managing lost-and-found items and claims on the DLSU Manila campus.

**Course:** CCINFOM (Section S40F), Group 1

## Team

| Member | Core Record |
|---|---|
| Li, Miguel Angelo P. | Item Record Management |
| Sy, Justin John Abraham F. | User Record Management |
| Tang, Shen Emmanuel D. | Claim Record Management |
| Wangkay, Qaantreulle Light G. | Campus Location Record Management |

## Features

- **Record management** (add, update, delete, view, list with filters): Users, Items, Claims, and Campus Locations.
- **Claim rules:** filing a claim marks the item Pending, approving one marks it Claimed and rejects the item's other pending claims, and only Lost and Found Staff can process claims.
- **Reports** (each asks for a year, or a year and month): Staff Activity, Found Items, Recovery Rate, and Claims.


## Project structure

- `src/lostfound/` Java source, in three tiers:
  - `ui/` presentation tier (Swing windows)
  - `service/` application tier (claim rules and reports)
  - `dao/` and `model/` data tier (all SQL lives in the DAOs)
- `database/schema/` table definitions
- `database/seed/` sample data
- `database/reports/` the report queries as plain SQL
- `config/` database connection settings (template only)
- `lib/` MySQL JDBC driver
- `docs/` proposal and ER diagram
