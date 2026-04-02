CREATE TABLE users
(
    id       SERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE alert_sources
(
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(255),
    type        VARCHAR(100),
    description VARCHAR(255),
    host        VARCHAR(255) NOT NULL
);

CREATE TABLE alerts
(
    id            SERIAL PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    description   TEXT,
    severity      INTEGER      NOT NULL,
    status        INTEGER      NOT NULL DEFAULT 0,
    source_id     INTEGER,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at   TIMESTAMP,
    created_by    INTEGER,
    assigned_to   INTEGER,
    fingerprint   VARCHAR(255) UNIQUE,
    generator_url VARCHAR(500) NOT NULL,
    instance      VARCHAR(255) NOT NULL,
    raw_data      TEXT
);

-- Create indexes for better performance
CREATE INDEX idx_alerts_status ON alerts (status);
CREATE INDEX idx_alerts_severity ON alerts (severity);
CREATE INDEX idx_alerts_created_at ON alerts (created_at);
CREATE INDEX idx_alerts_source ON alerts (source_id);
CREATE INDEX idx_users_username ON users (username);
CREATE INDEX idx_alerts_fingerprint ON alerts (fingerprint);

-- Добавляем внешние ключи после создания всех таблиц
ALTER TABLE alerts
    ADD CONSTRAINT fk_alerts_source
        FOREIGN KEY (source_id) REFERENCES alert_sources (id);

ALTER TABLE alerts
    ADD CONSTRAINT fk_alerts_created_by
        FOREIGN KEY (created_by) REFERENCES users (id);

ALTER TABLE alerts
    ADD CONSTRAINT fk_alerts_assigned_to
        FOREIGN KEY (assigned_to) REFERENCES users (id);