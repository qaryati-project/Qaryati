# ADR-003: History, timeline events and landmarks as separate provenance-aware tables

**Status:** Accepted

## Context
Each village needs a historical overview, a timeline of selected events and a set of
landmarks (springs, heritage and archaeological sites, religious sites, viewpoints).
Historical information comes from books, oral history or government records and must be
able to reference its source, but many entries have no documented source. The
specification also asks that village write access follows the village review workflow.

## Decision
- Three tables: `village_histories` (one overview per village, `UNIQUE (village_id)`),
  `historical_events` (title, start year, optional end year) and `landmarks` (type,
  optional coordinates).
- The overview is a separate table, not a column on `villages`: the history module stays
  independent from the village module, so it can be changed without touching village code.
- `source_id` is optional (`NULL`) and references the shared `sources` table from ADR-001.
  Provenance is encouraged but not required, because many historical facts are not
  documented ("where applicable" in the specification).
- Events allow negative years (BCE) and an optional end year for periods. The database
  checks `end_year >= start_year`; the service checks it too so the API returns a clear 400.
- Landmark types are a closed list (`SPRING`, `HERITAGE_SITE`, ...) enforced by a `CHECK`
  constraint and a Java enum. Coordinates are optional but must be given together.
- Write rule: create, update and delete are allowed only while the village is `DRAFT` or
  `REJECTED`, the same rule `VillageService` applies to editing a village. The rule lives in
  one place, `VillageAccessGuard.requireWritableVillage`, and is reused by population,
  events, landmarks and the overview. Reading follows `requireVisibleVillage`: regular
  users only see approved villages.
- Roles: `ADMIN` and `EDITOR` create and update, only `ADMIN` deletes.
- Every change is written to `audit_log` in the same transaction (ADR-002). For the
  overview the audit entry stores the text length only, to keep the audit table small.
- A source cannot be deleted while any population record, event, landmark or overview
  uses it (409 instead of a raw foreign-key error).

## Alternatives considered
- A `history` text column on `villages`: simpler, but couples the module to village code
  and cannot carry its own source or audit columns.
- Mandatory source on every event and landmark: stronger provenance, but would force
  invented references for undocumented facts.
- One generic "village fact" table for events and landmarks: fewer tables, but loses
  type-specific constraints (years, coordinates, landmark types).

## Consequences
+ Provenance, audit and the review-workflow rule are consistent with the population module.
+ Each table has precise constraints that the database enforces on its own.
- Verified-data states (`VERIFIED` / `DISPUTED`) are not used here: history is descriptive,
  so conflicts are handled by editing the entry and citing a source, not by a status.
- Events and landmarks of an approved village cannot be changed until the village returns
  to `DRAFT`; this matches the village workflow but needs an extra step for corrections.