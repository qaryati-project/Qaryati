# ERD: sources, audit, population, history and landmarks (Part 4)

GitHub renders the diagram below (Mermaid).

```mermaid
erDiagram
    VILLAGES ||--o{ POPULATION_RECORDS : "has history of"
    VILLAGES ||--o| VILLAGE_HISTORIES : "has one overview"
    VILLAGES ||--o{ HISTORICAL_EVENTS : "has timeline"
    VILLAGES ||--o{ LANDMARKS : "has"
    SOURCES  ||--o{ POPULATION_RECORDS : "documents (required)"
    SOURCES  |o--o{ VILLAGE_HISTORIES : "documents (optional)"
    SOURCES  |o--o{ HISTORICAL_EVENTS : "documents (optional)"
    SOURCES  |o--o{ LANDMARKS : "documents (optional)"

    SOURCES {
        bigint id PK
        varchar title
        varchar source_type
        varchar author
        varchar publisher
        int publication_year
        varchar url
        varchar created_by
        timestamptz created_at
    }
    POPULATION_RECORDS {
        bigint id PK
        bigint village_id FK
        bigint source_id FK
        int population
        int reference_year
        varchar status "UNVERIFIED, VERIFIED, DISPUTED"
        varchar notes
        varchar created_by
        timestamptz created_at
        varchar verified_by
        timestamptz verified_at
    }
    VILLAGE_HISTORIES {
        bigint id PK
        bigint village_id FK "UNIQUE"
        bigint source_id FK "nullable"
        text overview
        varchar created_by
        timestamptz created_at
    }
    HISTORICAL_EVENTS {
        bigint id PK
        bigint village_id FK
        bigint source_id FK "nullable"
        varchar title
        varchar description
        int start_year "BCE allowed"
        int end_year "nullable"
        varchar created_by
        timestamptz created_at
    }
    LANDMARKS {
        bigint id PK
        bigint village_id FK
        bigint source_id FK "nullable"
        varchar name_ar
        varchar name_en
        varchar landmark_type "closed list"
        double latitude "nullable"
        double longitude "nullable"
        varchar created_by
        timestamptz created_at
    }
    AUDIT_LOG {
        bigint id PK
        varchar entity_type
        bigint entity_id
        varchar action "CREATED, UPDATED, DELETED, VERIFIED"
        varchar performed_by
        timestamptz performed_at
        text details
    }
```

`AUDIT_LOG` has no foreign key on purpose: it references any entity by
(`entity_type`, `entity_id`), so the history of a deleted record is kept.

## Important modeling decisions

| Decision | Reason |
|---|---|
| Population is a history table, not a column on `villages` | The specification asks for records with value, year and source. |
| `UNIQUE (village_id, reference_year, source_id)` on population | One source gives one value per village and year. Different sources may disagree: both rows are kept and flagged `DISPUTED` (ADR-001). |
| `source_id` required for population, optional for history, events and landmarks | Demographic data must be traceable; many historical facts have no documented source. |
| `village_histories` is a separate table with `UNIQUE (village_id)` | One overview per village, and the history module stays independent from village code (ADR-003). |
| `ON DELETE CASCADE` from villages to its records | Deleting a village removes its dependent data. |
| No cascade from `sources` | A source used by any record cannot be deleted: the API returns 409 instead of a foreign-key error. |
| `CHECK` constraints on years, status, landmark type and coordinates | The database protects its own integrity even if the service is bypassed. |
| Audit log without foreign keys | The change history outlives the records it describes (ADR-002). |
| Indexes on every `source_id` and on (`village_id`, `start_year`) for events | Foreign-key joins and the timeline query ("events of one village ordered by year"). |