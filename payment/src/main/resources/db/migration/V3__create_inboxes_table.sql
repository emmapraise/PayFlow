-- V3__create_inboxes_table.sql
CREATE TABLE IF NOT EXISTS inboxes (
    id VARCHAR(255) NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    message_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    payload TEXT,
    inbox_status VARCHAR(50) NOT NULL,
    error_message TEXT,
    processed_at TIMESTAMP,
    CONSTRAINT pk_inboxes PRIMARY KEY (id),
    CONSTRAINT uk_inboxes_message_event UNIQUE (message_id, event_type)
);

CREATE INDEX IF NOT EXISTS idx_inboxes_message_id ON inboxes (message_id);
CREATE INDEX IF NOT EXISTS idx_inboxes_status ON inboxes (inbox_status);
