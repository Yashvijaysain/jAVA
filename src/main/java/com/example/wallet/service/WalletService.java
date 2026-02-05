package com.example.wallet.service;

import com.example.wallet.api.WalletBalanceResponse;
import com.example.wallet.api.WalletOperationRequest;
import com.example.wallet.domain.OperationType;
import com.example.wallet.domain.Wallet;
import com.example.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public WalletBalanceResponse applyOperation(WalletOperationRequest request) {
        Wallet wallet = walletRepository.findByIdForUpdate(request.walletId())
                .orElseThrow(() -> new WalletNotFoundException(request.walletId()));

        BigDecimal updatedBalance = switch (request.operationType()) {
            case DEPOSIT -> wallet.getBalance().add(request.amount());
            case WITHDRAW -> withdraw(wallet, request.walletId(), request.amount());
        };

        wallet.setBalance(updatedBalance);
        return new WalletBalanceResponse(wallet.getId(), wallet.getBalance());
    }

    @Transactional(readOnly = true)
    public WalletBalanceResponse getBalance(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return new WalletBalanceResponse(wallet.getId(), wallet.getBalance());
    }

    private BigDecimal withdraw(Wallet wallet, UUID walletId, BigDecimal amount) {
        BigDecimal updated = wallet.getBalance().subtract(amount);
        if (updated.signum() < 0) {
            throw new InsufficientFundsException(walletId);
        }
        return updated;
    }
}
