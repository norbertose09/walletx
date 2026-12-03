
CREATE TABLE idempotency_keys (
                                  id UUID PRIMARY KEY,

                                  user_id UUID NOT NULL,

                                  idempotency_key VARCHAR(255) NOT NULL,

                                  operation_type VARCHAR(30) NOT NULL,

                                  request_hash VARCHAR(64) NOT NULL,

                                  status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',

                                  transaction_id UUID,

                                  response_body JSONB,

                                  response_status INTEGER,

                                  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  expires_at TIMESTAMPTZ,

                                  CONSTRAINT fk_idempotency_user
                                      FOREIGN KEY (user_id)
                                          REFERENCES users(id),

                                  CONSTRAINT fk_idempotency_transaction
                                      FOREIGN KEY (transaction_id)
                                          REFERENCES transactions(id),

                                  CONSTRAINT uq_user_idempotency_operation
                                      UNIQUE (user_id, operation_type, idempotency_key),

                                  CONSTRAINT chk_idempotency_operation
                                      CHECK (
                                          operation_type IN (
                                                             'DEPOSIT',
                                                             'WITHDRAWAL',
                                                             'TRANSFER'
                                              )
                                          ),

                                  CONSTRAINT chk_idempotency_status
                                      CHECK (
                                          status IN (
                                                     'IN_PROGRESS',
                                                     'COMPLETED',
                                                     'FAILED'
                                              )
                                          )
);

CREATE INDEX idx_idempotency_transaction
    ON idempotency_keys(transaction_id);

CREATE INDEX idx_idempotency_expiration
    ON idempotency_keys(expires_at);
