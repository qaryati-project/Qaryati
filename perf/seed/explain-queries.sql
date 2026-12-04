\echo '--- 1. name search, page query'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM villages
WHERE LOWER(name_ar) LIKE LOWER('%Beit%')
   OR LOWER(name_en) LIKE LOWER('%Beit%')
   OR LOWER(old_names) LIKE LOWER('%Beit%')
ORDER BY name_ar ASC
LIMIT 20 OFFSET 200;

\echo '--- 2. name search, count query (Spring Page runs it too)'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM villages
WHERE LOWER(name_ar) LIKE LOWER('%Beit%')
   OR LOWER(name_en) LIKE LOWER('%Beit%')
   OR LOWER(old_names) LIKE LOWER('%Beit%');

\echo '--- 3. governorate filter'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM villages
WHERE LOWER(governorate) = LOWER('Nablus')
ORDER BY name_ar ASC
LIMIT 20;

\echo '--- 4. village details by id'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM villages WHERE id = 12000;

\echo '--- 5. existing indexes'
\d villages