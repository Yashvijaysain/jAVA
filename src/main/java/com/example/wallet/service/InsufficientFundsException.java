package com.example.wallet.service;

import java.util.UUID;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(UUID walletId) {
        super("Insufficient funds for wallet: " + walletId);
    }
}
