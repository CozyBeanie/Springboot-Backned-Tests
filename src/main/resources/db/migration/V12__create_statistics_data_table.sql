CREATE TABLE IF NOT EXISTS chart_data (
    chart_data_id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    data JSONB,
    time TIMESTAMP
);
