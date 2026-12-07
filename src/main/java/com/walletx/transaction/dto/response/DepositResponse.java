package com.walletx.transaction.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DepositResponse (
        UUID transactionId,
        String reference,
        Long amountMinor,
        String currency,
        String status,
        OffsetDateTime createdAt
){
}
