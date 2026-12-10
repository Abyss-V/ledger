package com.ledgerflow.backend.wallet;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity(name="wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "wallet_card_number", nullable = false, unique = true)
    private UUID walletCardNumber;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    private Instant createdAt = Instant.now();
    @PrePersist
    private void generateWalletCardNumber() {
        if (walletCardNumber == null) {
            walletCardNumber = UUID.randomUUID();
        }
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
       this.id = id;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getWalletCardNumber() {
        return walletCardNumber;
    }
}
