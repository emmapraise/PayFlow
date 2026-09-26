-- V2__create_outboxes_table.sql
CREATE TABLE IF NOT EXISTS outboxes (
    id VARCHAR(255) NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    type VARCHAR(255) NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    outbox_status VARCHAR(50) NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    processed_at TIMESTAMP,
    CONSTRAINT pk_outboxes PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_outboxes_event_id ON outboxes (event_id);
CREATE INDEX IF NOT EXISTS idx_outboxes_status_created ON outboxes (outbox_status, created_at);
