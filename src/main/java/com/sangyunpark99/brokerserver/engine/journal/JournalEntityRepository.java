package com.sangyunpark99.brokerserver.engine.journal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntityRepository extends JpaRepository<JournalEntity, Long> {
}
