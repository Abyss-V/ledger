package com.ledgerflow.backend.wallet;


import com.ledgerflow.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FundingHistoryRepository extends JpaRepository<Funding, UUID> {

    Optional<Funding> findByIdempotencyKey(UUID id);
    List<Funding> findByUser(User user);
}
