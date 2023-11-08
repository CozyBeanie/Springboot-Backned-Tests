-- Drop the existing foreign key constraint
ALTER TABLE country_log DROP CONSTRAINT country_log_country_id_fkey;

-- Add a new foreign key constraint with ON DELETE CASCADE
ALTER TABLE country_log
    ADD CONSTRAINT country_log_country_id_fkey
        FOREIGN KEY (country_id)
            REFERENCES country(country_id)
            ON DELETE CASCADE;
