DROP TABLE tourism_trend;

ALTER TABLE country
ADD COLUMN tourism_trend text DEFAULT '[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]',
ADD COLUMN days_until_100_tourists INT;
