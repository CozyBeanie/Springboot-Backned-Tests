ALTER TABLE city
    ADD COLUMN country_id integer,
    ADD CONSTRAINT city_country_id_fkey
        FOREIGN KEY (country_id)
            REFERENCES country(country_id)
            ON DELETE CASCADE;