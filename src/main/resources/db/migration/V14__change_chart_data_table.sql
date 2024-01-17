ALTER TABLE chart_data RENAME TO popular_countries;
ALTER TABLE popular_countries ADD COLUMN total_tourists INTEGER;
ALTER TABLE popular_countries ADD COLUMN tourists_by_country VARCHAR;
ALTER TABLE popular_countries RENAME COLUMN data TO chart_data;
