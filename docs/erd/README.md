# Qaryati Physical ERD - V17

The updated ERD contains 12 application tables, 119 columns and 15 foreign keys, excluding Flyway metadata.

The V17 diagram is based on the verified V15 schema and the V16 and V17 SQL migrations.

## ERD Files

- Qaryati-ERD-V17.drawio: Current editable diagram.
- Qaryati-ERD-V17.png: Current physical ERD.
- Qaryati-ERD.drawio: Previous V15 editable diagram.
- Qaryati-ERD.png: Previous V15 diagram.

## Schema Updates

V16 adds the cultural_characteristics table with 11 columns and two foreign keys referencing villages and sources.

V17 adds three GIN trigram indexes for village name searches and one B-tree index for governorate filtering.

## Relationships

Every village child requires exactly one village. A village may have zero or many children of each type, except village_histories, which has a unique village_id.

Village foreign keys use ON DELETE CASCADE.

A population record requires one source. Economic activities, public facilities, historical events, landmarks, village histories and cultural characteristics may reference zero or one source.

Source foreign keys use the default NO ACTION behavior. Nearby places have no source foreign key.

## Keys and Notation

- PK: Primary key.
- FK: Foreign key.
- UQ: Single-column unique constraint.
- U1: Composite unique constraint.
- NN: NOT NULL.
- NULL: Nullable.

All tables use id as their primary key.

The population_records table has a composite unique constraint on village_id, reference_year and source_id.

Users have unique usernames and emails. Villages have unique slugs.

Users and audit_log have no declared foreign keys.

Check constraints, defaults and indexes are defined in the SQL migrations.

## Current Schema

The V17 diagram reflects the integrated migration structure. The original V15 files are retained for reference.
