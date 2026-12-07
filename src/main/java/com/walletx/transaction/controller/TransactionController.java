package com.walletx.transaction.controller;


import com.walletx.transaction.dto.request.DepositRequest;
import com.walletx.transaction.dto.response.DepositResponse;
import com.walletx.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @PostMapping("/deposits/{userId}")
    public DepositResponse initiateDeposit(
            @PathVariable UUID userId,
            @Valid @RequestBody DepositRequest request
            ){
        return transactionService.initiateDeposit(userId, request);
    }
}
