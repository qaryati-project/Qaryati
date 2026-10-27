-- Update Sebastia village coordinates

UPDATE villages
SET
    latitude = 32.276890,
    longitude = 35.195300,
    updated_at = CURRENT_TIMESTAMP
WHERE name_en = 'Sebastia'
  AND name_ar = 'سبسطية';