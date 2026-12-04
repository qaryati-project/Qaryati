-- Name search uses LOWER(col) LIKE '%term%'. A leading wildcard cannot use a
-- B-tree, so every search scanned the whole table twice (page + count query).
-- Trigram GIN indexes let PostgreSQL find the candidate rows from the index.
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_villages_name_ar_trgm
    ON villages USING gin (lower(name_ar) gin_trgm_ops);

CREATE INDEX idx_villages_name_en_trgm
    ON villages USING gin (lower(name_en) gin_trgm_ops);

CREATE INDEX idx_villages_old_names_trgm
    ON villages USING gin (lower(old_names) gin_trgm_ops);

-- The governorate filter compares LOWER(governorate) = LOWER(:value).
CREATE INDEX idx_villages_governorate_lower
    ON villages (lower(governorate));