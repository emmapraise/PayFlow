-- V1__create_accounts_table.sql
CREATE TABLE IF NOT EXISTS accounts (
    id VARCHAR(255) NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    user_id VARCHAR(255) NOT NULL,
    owner_type VARCHAR(50) NOT NULL,
    account_number VARCHAR(50) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    available_balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    reserved_balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT uq_accounts_account_number UNIQUE (account_number)
);

CREATE INDEX IF NOT EXISTS idx_accounts_user_id ON accounts (user_id);
