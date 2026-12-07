package com.walletx.transaction.service;

import com.walletx.common.exception.WalletNotFoundException;
import com.walletx.transaction.dto.request.DepositRequest;
import com.walletx.transaction.dto.response.DepositResponse;
import com.walletx.transaction.entity.Transaction;
import com.walletx.transaction.repository.TransactionRepository;
import com.walletx.wallet.entity.Wallet;
import com.walletx.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final TransactionReferenceGenerator referenceGenerator;

    public TransactionService(TransactionRepository transactionRepository,
                              WalletRepository walletRepository,
                              TransactionReferenceGenerator referenceGenerator) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.referenceGenerator = referenceGenerator;
    }


    @Transactional
    public DepositResponse initiateDeposit(UUID userId, DepositRequest request){
        //find the customer's NGN wallet
        Wallet wallet = walletRepository
                .findByUserIdAndCurrency(userId,"NGN")
                .orElseThrow(()-> new WalletNotFoundException(userId));

        //create a pending deposit
        Transaction transaction = new Transaction();

        transaction.setReference(referenceGenerator.generate());
        transaction.setTransactionType("DEPOSIT");
        transaction.setStatus("PENDING");
        transaction.setAmountMinor(request.amountMinor());
        transaction.setCurrency(wallet.getCurrency());
        transaction.setSourceWallet(null);
        transaction.setDestinationWallet(wallet);
        transaction.setDescription("Wallet deposit");

        //save the transaction
        Transaction savedTransaction = transactionRepository.save(transaction);

        //return the response
        return new DepositResponse(
                savedTransaction.getId(),
                savedTransaction.getReference(),
                savedTransaction.getAmountMinor(),
                savedTransaction.getCurrency(),
                savedTransaction.getStatus(),
                savedTransaction.getCreatedAt()
        );


    }

    @Transactional(readOnly = true)
    public Optional<Transaction> getTransactionByReference(String reference){
        return transactionRepository.findByReference(reference);
    }
}
