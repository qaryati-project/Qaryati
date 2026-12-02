# Qaryati physical ERD — V15

Verified against local PostgreSQL schema: 11 application tables, 108 columns, 13 foreign keys. Flyway metadata excluded. Culture migrations after V15 are not included; regenerate after integration.

## Relationships

Every village child requires exactly one village. A village may have zero or many children of each type, except village_histories (zero or one, UNIQUE village_id). Village foreign keys use ON DELETE CASCADE. Sources may be referenced by zero or many rows. A population record requires one source; economic activities, public facilities, historical events, landmarks and village histories may reference zero or one source. Source foreign keys use default NO ACTION. Nearby places have no source foreign key.

## Keys and notation

All tables use id as primary key. UQ marks a single-column unique constraint. U1 marks the single composite UNIQUE (village_id, reference_year, source_id) on population_records; none of these columns is individually unique by that constraint. Users have unique username and email; villages have unique slug. NN denotes NOT NULL. NULL denotes nullable. Numeric precision and scale were not included in the metadata query; numeric is shown without precision. Check constraints, defaults and indexes are outside the diagram scope.

Users and audit_log have no declared foreign keys. Actor names and audit entity identifiers are application-level references, not database-enforced relationships.

Green headers identify economic_activities (V14) and public_facilities (V15). Blue edges link villages; teal edges link sources. Cardinality labels are min..max. Draw.io is editable; PNG is a static overview.
