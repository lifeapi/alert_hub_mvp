ALTER TABLE alerts
    ALTER COLUMN generator_url TYPE VARCHAR(1024) USING generator_url::VARCHAR(1024);