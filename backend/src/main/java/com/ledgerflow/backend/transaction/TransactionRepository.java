package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    public List<Transaction> findBySender(User sender);
    public List<Transaction> findByReceiver(User receiver);
    public Optional<Transaction> findByIdAndReceiver(UUID id,User receiver);
    public Optional<Transaction> findByIdAndSender(UUID id,User sender);
    public Optional<Transaction> findBySenderAndIdempotencyKey(User sender,UUID id);
}
