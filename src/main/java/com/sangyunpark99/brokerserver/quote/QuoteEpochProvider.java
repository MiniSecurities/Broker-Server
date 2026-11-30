package com.sangyunpark99.brokerserver.quote;

import com.sangyunpark99.brokerserver.quote.repository.QuoteEpochRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class QuoteEpochProvider {

    private final long epoch;

    public QuoteEpochProvider(QuoteEpochRepository quoteEpochRepository) {
        this.epoch = quoteEpochRepository.save(new QuoteEpoch(LocalDateTime.now())).getId();
        log.info("시세 회차 {} 시작", epoch);
    }

    public long current() {
        return epoch;
    }
}
