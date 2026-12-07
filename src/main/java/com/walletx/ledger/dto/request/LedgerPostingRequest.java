package com.walletx.ledger.dto.request;
import com.walletx.ledger.entity.EntryType;

import java.util.UUID;

public record LedgerPostingRequest(
        UUID ledgerAccountId,
        EntryType entryType,
        Long amountMinor
){}