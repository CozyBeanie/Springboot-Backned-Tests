CREATE TABLE IF NOT EXISTS country_log
(
    country_log_id SERIAL PRIMARY KEY,
    logAction VARCHAR(10),
    country_id INT,
    user_name VARCHAR(15),
    time TIMESTAMP,
    FOREIGN KEY (country_id) REFERENCES country(country_id)
);
