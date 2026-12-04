-- Performance test data for the LOCAL database qaryati_perf only.
-- Never run this against the shared Neon database.
-- It assumes a fresh database (ids start at 1).

BEGIN;

-- 20 sources
INSERT INTO sources (title, source_type, author, publisher, publication_year, created_by)
SELECT 'Perf source ' || n,
       (ARRAY['CENSUS','BOOK','ARTICLE','GOVERNMENT_RECORD','ORAL_HISTORY','WEBSITE','OTHER'])[1 + n % 7],
       'Perf author',
       'Perf publisher',
       1950 + n,
       'seed'
FROM generate_series(1, 20) AS n;

-- 5,000 DRAFT villages: targets of the write scenario (writes are allowed on DRAFT only)
INSERT INTO villages (name_ar, name_en, slug, description, governorate, municipality,
                      latitude, longitude, status, old_names, name_origin)
SELECT
    (ARRAY['Beit','Deir','Kafr','Tal','Ain','Khirbet','Wadi','Jabal'])[1 + n % 8] || ' '
        || (ARRAY['Zeitun','Hajar','Nahr','Sahl','Karm','Burj','Qasr'])[1 + n % 7] || ' ' || n,
    (ARRAY['Beit','Deir','Kafr','Tal','Ain','Khirbet','Wadi','Jabal'])[1 + n % 8] || ' '
        || (ARRAY['Zeitun','Hajar','Nahr','Sahl','Karm','Burj','Qasr'])[1 + n % 7] || ' ' || n,
    'perf-village-' || n,
    'Seeded village number ' || n || ' used for performance testing.',
    (ARRAY['Nablus','Ramallah','Hebron','Jenin','Tulkarm','Qalqilya',
           'Salfit','Tubas','Jericho','Bethlehem','Jerusalem'])[1 + n % 11],
    'Municipality ' || (n % 50),
    31.0 + (n % 2000) / 1000.0,
    34.5 + (n % 1000) / 1000.0,
    'DRAFT',
    CASE WHEN n % 3 = 0 THEN 'Old name ' || n ELSE NULL END,
    CASE WHEN n % 5 = 0 THEN 'Name origin ' || n ELSE NULL END
FROM generate_series(1, 5000) AS n;

-- 25,000 APPROVED villages: targets of the read scenario
INSERT INTO villages (name_ar, name_en, slug, description, governorate, municipality,
                      latitude, longitude, status, old_names, name_origin)
SELECT
    (ARRAY['Beit','Deir','Kafr','Tal','Ain','Khirbet','Wadi','Jabal'])[1 + n % 8] || ' '
        || (ARRAY['Zeitun','Hajar','Nahr','Sahl','Karm','Burj','Qasr'])[1 + n % 7] || ' ' || n,
    (ARRAY['Beit','Deir','Kafr','Tal','Ain','Khirbet','Wadi','Jabal'])[1 + n % 8] || ' '
        || (ARRAY['Zeitun','Hajar','Nahr','Sahl','Karm','Burj','Qasr'])[1 + n % 7] || ' ' || n,
    'perf-village-' || n,
    'Seeded village number ' || n || ' used for performance testing.',
    (ARRAY['Nablus','Ramallah','Hebron','Jenin','Tulkarm','Qalqilya',
           'Salfit','Tubas','Jericho','Bethlehem','Jerusalem'])[1 + n % 11],
    'Municipality ' || (n % 50),
    31.0 + (n % 2000) / 1000.0,
    34.5 + (n % 1000) / 1000.0,
    'APPROVED',
    CASE WHEN n % 3 = 0 THEN 'Old name ' || n ELSE NULL END,
    CASE WHEN n % 5 = 0 THEN 'Name origin ' || n ELSE NULL END
FROM generate_series(5001, 30000) AS n;

-- 5 population records for every APPROVED village (125,000 rows)
INSERT INTO population_records (village_id, source_id, population, reference_year, status, created_by)
SELECT v.id,
       (SELECT min(id) FROM sources) + (v.id + y.n) % 20,
       500 + (v.id * 7 + y.n * 13) % 20000,
       y.yr,
       'UNVERIFIED',
       'seed'
FROM villages v
CROSS JOIN (VALUES (1, 1997), (2, 2007), (3, 2017), (4, 2022), (5, 2025)) AS y(n, yr)
WHERE v.status = 'APPROVED';

COMMIT;

ANALYZE sources;
ANALYZE villages;
ANALYZE population_records;

SELECT 'villages' AS table_name, count(*) FROM villages
UNION ALL SELECT 'population_records', count(*) FROM population_records
UNION ALL SELECT 'sources', count(*) FROM sources;

SELECT status, min(id) AS min_id, max(id) AS max_id, count(*) AS total
FROM villages GROUP BY status ORDER BY status;