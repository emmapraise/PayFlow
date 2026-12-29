-- V1__create_payments_table.sql
CREATE TABLE IF NOT EXISTS payments (
    id VARCHAR(255) NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    user_id VARCHAR(255) NOT NULL,
    source_account_id VARCHAR(255) NOT NULL,
    destination_account_id VARCHAR(255) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    payment_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    reference_id VARCHAR(255) NOT NULL,
    idempotency_key VARCHAR(255),
    currency VARCHAR(10) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uq_payments_reference_id UNIQUE (reference_id),
    CONSTRAINT uq_payments_idempotency_key UNIQUE (idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_payments_user_id ON payments (user_id);
CREATE INDEX IF NOT EXISTS idx_payments_reference_id ON payments (reference_id);
CREATE INDEX IF NOT EXISTS idx_payments_idempotency_key ON payments (idempotency_key);
