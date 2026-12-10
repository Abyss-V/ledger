package com.ledgerflow.backend.user;

import com.ledgerflow.backend.wallet.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    public Optional<User> findByUsername(String username);
    public Optional<User> findByEmail(String email);
    public Optional<User> findByIdAndWalletId(UUID id, Wallet wallet);
}
