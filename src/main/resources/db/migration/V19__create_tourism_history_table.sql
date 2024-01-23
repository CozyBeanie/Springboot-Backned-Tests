CREATE TABLE IF NOT EXISTS tourism_trend (
    tourism_history_id SERIAL PRIMARY KEY,
    time TIMESTAMP,
    country_tourism_trend text
);
