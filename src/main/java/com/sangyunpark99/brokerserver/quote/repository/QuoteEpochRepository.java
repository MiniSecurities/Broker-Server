package com.sangyunpark99.brokerserver.quote.repository;

import com.sangyunpark99.brokerserver.quote.QuoteEpoch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuoteEpochRepository extends JpaRepository<QuoteEpoch, Long> {
}
