
CREATE TABLE transactions (
                              id UUID PRIMARY KEY,

                              reference VARCHAR(100) NOT NULL UNIQUE,

                              transaction_type VARCHAR(20) NOT NULL,

                              status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                              amount_minor BIGINT NOT NULL,

                              currency VARCHAR(3) NOT NULL,

                              source_wallet_id UUID,

                              destination_wallet_id UUID,

                              description VARCHAR(255),

                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT chk_transaction_amount
                                  CHECK (amount_minor > 0),

                              CONSTRAINT chk_transaction_type
                                  CHECK (
                                      transaction_type IN (
                                                           'DEPOSIT',
                                                           'WITHDRAWAL',
                                                           'TRANSFER'
                                          )
                                      ),

                              CONSTRAINT chk_transaction_status
                                  CHECK (
                                      status IN (
                                                 'PENDING',
                                                 'PROCESSING',
                                                 'COMPLETED',
                                                 'FAILED',
                                                 'REVERSED'
                                          )
                                      ),

                              CONSTRAINT fk_transaction_source_wallet
                                  FOREIGN KEY (source_wallet_id)
                                      REFERENCES wallets(id),

                              CONSTRAINT fk_transaction_destination_wallet
                                  FOREIGN KEY (destination_wallet_id)
                                      REFERENCES wallets(id),

                              CONSTRAINT chk_transaction_wallets
                                  CHECK (
                                      (
                                          transaction_type = 'DEPOSIT'
                                              AND source_wallet_id IS NULL
                                              AND destination_wallet_id IS NOT NULL
                                          )
                                          OR
                                      (
                                          transaction_type = 'WITHDRAWAL'
                                              AND source_wallet_id IS NOT NULL
                                              AND destination_wallet_id IS NULL
                                          )
                                          OR
                                      (
                                          transaction_type = 'TRANSFER'
                                              AND source_wallet_id IS NOT NULL
                                              AND destination_wallet_id IS NOT NULL
                                              AND source_wallet_id <> destination_wallet_id
                                          )
                                      )
);

CREATE INDEX idx_transactions_source_wallet
    ON transactions(source_wallet_id);

CREATE INDEX idx_transactions_destination_wallet
    ON transactions(destination_wallet_id);

CREATE INDEX idx_transactions_created_at
    ON transactions(created_at);
