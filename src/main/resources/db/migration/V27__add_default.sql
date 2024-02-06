ALTER TABLE country
DROP COLUMN tourism_trend,
ADD COLUMN tourism_trend TEXT DEFAULT '[{"name":"Tourismusverlauf","series":[]},{"name":"Voraussichtlicher Tourismus","series":[]}]';
