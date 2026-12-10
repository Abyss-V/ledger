package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class CreateTransactionRequest {
        @NotBlank(message="you must enter receiver username")
        private String receiver;
        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        @Digits(integer=12,fraction = 2)
        private BigDecimal amount;
        @NotBlank(message = "you must enter description of this transaction")
        @Size(max = 255)
        private String description;

    public CreateTransactionRequest(String receiver, BigDecimal amount, String description) {
        this.receiver = receiver;
        this.amount = amount;
        this.description = description;
    }


        public String getReceiver() {
            return receiver;
        }

        public void setReceiver(String receiver) {
            this.receiver = receiver;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }


    }


