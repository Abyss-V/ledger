package com.ledgerflow.backend.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class WalletResponse {
    private UUID walletCardNumber;
    private BigDecimal amount;
    private Instant createdAt;

    public WalletResponse(UUID walletCardNumber, BigDecimal amount, Instant createdAt) {
        this.walletCardNumber = walletCardNumber;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public UUID getWalletCardNumber() {
        return walletCardNumber;
    }

    public void setWalletCardNumber(UUID walletCardNumber) {
        this.walletCardNumber = walletCardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
