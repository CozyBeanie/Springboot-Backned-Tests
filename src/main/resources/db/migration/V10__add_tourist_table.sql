CREATE TABLE IF NOT EXISTS tourist_group (
    tourist_group_id SERIAL PRIMARY KEY,
    country_id INT,
    time TIMESTAMP,
    group_size INT
);
