
CREATE TABLE ledger_accounts (
                                 id UUID PRIMARY KEY,

                                 wallet_id UUID NOT NULL,

                                 account_type VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER_WALLET',

                                 currency VARCHAR(3) NOT NULL,

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_ledger_wallet
                                     FOREIGN KEY (wallet_id)
                                         REFERENCES wallets(id),

                                 CONSTRAINT uq_ledger_wallet
                                     UNIQUE (wallet_id),

                                 CONSTRAINT chk_ledger_account_type
                                     CHECK (account_type IN ('CUSTOMER_WALLET', 'SYSTEM'))
);

CREATE TABLE ledger_entries (
                                id UUID PRIMARY KEY,

                                transaction_id UUID NOT NULL,

                                ledger_account_id UUID NOT NULL,

                                entry_type VARCHAR(10) NOT NULL,

                                amount_minor BIGINT NOT NULL,

                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_entry_transaction
                                    FOREIGN KEY (transaction_id)
                                        REFERENCES transactions(id),

                                CONSTRAINT fk_entry_account
                                    FOREIGN KEY (ledger_account_id)
                                        REFERENCES ledger_accounts(id),

                                CONSTRAINT chk_entry_type
                                    CHECK (entry_type IN ('DEBIT', 'CREDIT')),

                                CONSTRAINT chk_entry_amount
                                    CHECK (amount_minor > 0)
);

CREATE INDEX idx_ledger_entries_transaction
    ON ledger_entries(transaction_id);

CREATE INDEX idx_ledger_entries_account
    ON ledger_entries(ledger_account_id);
