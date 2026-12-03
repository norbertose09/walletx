-- Create users table
CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       full_name VARCHAR(150) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create wallets table
CREATE TABLE wallets (
                         id UUID PRIMARY KEY,
                         user_id UUID NOT NULL,
                         currency VARCHAR(3) NOT NULL,
                         balance_minor BIGINT NOT NULL DEFAULT 0,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT fk_wallet_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id),

                         CONSTRAINT chk_wallet_balance
                         CHECK (balance_minor >= 0),

    CONSTRAINT uq_user_currency
        UNIQUE (user_id, currency)
    );
