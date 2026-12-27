package com.nexus.core.repository;

import com.nexus.core.model.entities.LogisticsPayQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LogisticsPayQuoteRepo extends JpaRepository<LogisticsPayQuote, Long> {

    Optional<LogisticsPayQuote> findByQuoteRef(String quoteRef);

    Optional<LogisticsPayQuote> findByIdempotencyKey(String idempotencyKey);
}
