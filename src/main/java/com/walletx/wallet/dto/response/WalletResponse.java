package com.walletx.wallet.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WalletResponse
   (UUID id,
    UUID userId,
    String currency,
    Long balanceMinor,
    OffsetDateTime createdAt
            )
    {}
