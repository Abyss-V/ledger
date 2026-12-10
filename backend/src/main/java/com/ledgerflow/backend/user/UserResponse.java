package com.ledgerflow.backend.user;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.wallet.Wallet;

import java.time.Instant;

public class UserResponse {

        private String username;
        private String email;
        private Role role;
        private String adresse;
        private String number;
        private Wallet walletId;
        private Instant createdAt;
        public UserResponse(String username, String email, Role role, String adresse, String number, Wallet walletId, Instant createdAt) {
            this.username = username;
            this.email = email;

            this.role = role;
            this.adresse = adresse;
            this.number = number;
            this.walletId = walletId;
            this.createdAt = createdAt;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Wallet getWalletId() {
        return walletId;
    }

    public void setWalletId(Wallet walletId) {
        this.walletId = walletId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
