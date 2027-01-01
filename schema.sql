-- Kpe's Studio MoMo demo database
-- Run this once in MySQL Workbench or phpMyAdmin.
-- The Java MySQLStore also creates the two tables automatically.

CREATE DATABASE IF NOT EXISTS momo_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE momo_db;

CREATE TABLE IF NOT EXISTS momo_accounts (
    phone VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    pin_hash CHAR(64) NOT NULL,
    balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    failed_attempts INT NOT NULL DEFAULT 0,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER',      -- CUSTOMER, AGENT or ADMIN
    commission DECIMAL(14,2) NOT NULL DEFAULT 0.00,    -- commission earned (agents only)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS momo_history (
    history_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_phone VARCHAR(20) NOT NULL,
    record_text VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_momo_history_account
        FOREIGN KEY (account_phone)
        REFERENCES momo_accounts(phone)
        ON DELETE CASCADE,
    INDEX idx_momo_history_account (account_phone, history_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Upgrading a database made by an older version? The Java MySQLStore does this by itself,
-- or run these two lines once:
--   ALTER TABLE momo_accounts ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER';
--   ALTER TABLE momo_accounts ADD COLUMN commission DECIMAL(14,2) NOT NULL DEFAULT 0.00;
