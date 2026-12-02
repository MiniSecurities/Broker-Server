package com.sangyunpark99.brokerserver.common.config;

import com.sangyunpark99.brokerserver.engine.OrderBook;
import com.sangyunpark99.brokerserver.engine.QueuedEngine;
import com.sangyunpark99.brokerserver.engine.journal.DbJournal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MatchingEngineConfig {

    @Bean
    public QueuedEngine queuedEngine(DbJournal dbJournal) {
        return new QueuedEngine(new OrderBook(), dbJournal);
    }
}
