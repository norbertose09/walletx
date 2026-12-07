package com.walletx.transaction.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DepositRequest (
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than 0")
        Long amountMinor
){
}
