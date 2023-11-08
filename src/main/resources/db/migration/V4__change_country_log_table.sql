DROP TABLE IF EXISTS country_log;

CREATE TABLE IF NOT EXISTS country_log (
    id SERIAL PRIMARY KEY,
    country_id INT,
    user_name VARCHAR(10),
    time TIMESTAMP,
    changes JSONB,
    FOREIGN KEY (country_id) REFERENCES country(country_id)
    );
