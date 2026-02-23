package com.wallet.exception;

import java.util.UUID;

public class WalletNotFoundException extends WalletException {
    public WalletNotFoundException(UUID walletId) {
        super("Wallet not found: " + walletId, "WALLET_NOT_FOUND");
    }
}
