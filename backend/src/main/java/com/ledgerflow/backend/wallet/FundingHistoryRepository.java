package com.ledgerflow.backend.wallet;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FundingHistoryRepository extends JpaRepository<Funding, UUID> {

    Optional<Funding> findByIdempotencyKey(UUID id);
}
