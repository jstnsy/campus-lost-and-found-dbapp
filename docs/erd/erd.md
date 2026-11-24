# Entity Relationship Diagram

```mermaid
erDiagram
    campus_locations ||--o{ items : "found at"
    users ||--o{ items : "found_by"
    items ||--o{ claims : "is claimed in"
    users ||--o{ claims : "claimant_id"
    users |o--o{ claims : "processed_by (staff, optional)"

    campus_locations {
        int location_id PK
        varchar building_name
        varchar specific_area
        enum location_type
    }
    users {
        int user_id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar contact_number
        enum role
        enum department
    }
    items {
        int item_id PK
        varchar item_name
        text description
        enum category
        int location_id FK
        date date_found
        int found_by FK
        enum item_status
    }
    claims {
        int claim_id PK
        int item_id FK
        int claimant_id FK
        date claim_date
        enum claim_status
        text claim_reason
        int processed_by FK
        date processed_date
    }
```
