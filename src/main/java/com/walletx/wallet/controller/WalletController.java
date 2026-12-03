package com.walletx.wallet.controller;


import com.walletx.wallet.dto.response.WalletResponse;
import com.walletx.wallet.service.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/user/{userId}")
    public WalletResponse getWallet(@PathVariable UUID userId){
        return walletService.getWallet(userId);
    }
}
