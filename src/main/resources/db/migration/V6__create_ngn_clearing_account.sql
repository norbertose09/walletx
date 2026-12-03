
-- Ensure only one system account exists
-- for each account type and currency.
CREATE UNIQUE INDEX uq_system_ledger_account_type_currency
    ON ledger_accounts (account_type, currency)
    WHERE wallet_id IS NULL;

-- Create WalletX's NGN clearing account.
INSERT INTO ledger_accounts (
    id,
    wallet_id,
    account_type,
    currency,
    created_at
)
VALUES (
           gen_random_uuid(),
           NULL,
           'SYSTEM',
           'NGN',
           NOW()
       );
