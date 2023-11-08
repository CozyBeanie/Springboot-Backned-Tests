CREATE TABLE IF NOT EXISTS country
(
    country_id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    capital VARCHAR(255),
    currency VARCHAR(255)
);
