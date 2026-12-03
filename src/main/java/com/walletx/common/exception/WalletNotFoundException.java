package com.walletx.common.exception;

import java.util.UUID;

public class WalletNotFoundException extends RuntimeException{
    public WalletNotFoundException(UUID userId) {
        super("No NGN Wallet found for user: " + userId);
    }
}
