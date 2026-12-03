package com.walletx.wallet.service;

import com.walletx.common.exception.WalletNotFoundException;
import com.walletx.user.entity.User;
import com.walletx.wallet.dto.response.WalletResponse;
import com.walletx.wallet.entity.LedgerAccount;
import com.walletx.wallet.entity.Wallet;
import com.walletx.wallet.repository.LedgerAccountRepository;
import com.walletx.wallet.repository.WalletRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final LedgerAccountRepository ledgerAccountRepository;

    public WalletService(WalletRepository walletRepository,
                         LedgerAccountRepository ledgerAccountRepository) {
        this.walletRepository = walletRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
    }

    @Transactional
    public Wallet createDefaultWallet(User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setCurrency("NGN");
        wallet.setBalanceMinor(0L);

        Wallet savedWallet = walletRepository.save(wallet);

        LedgerAccount ledgerAccount = new LedgerAccount();
        ledgerAccount.setWallet(savedWallet);
        ledgerAccount.setCurrency("NGN");

        ledgerAccountRepository.save(ledgerAccount);

        return savedWallet;
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID userId){

        Wallet wallet = walletRepository
                .findByUserIdAndCurrency(userId, "NGN")
                .orElseThrow(() -> new WalletNotFoundException(userId));

        return new WalletResponse(
                wallet.getId(),
                wallet.getUser().getId(),
                wallet.getCurrency(),
                wallet.getBalanceMinor(),
                wallet.getCreatedAt()
        );
    }
}
