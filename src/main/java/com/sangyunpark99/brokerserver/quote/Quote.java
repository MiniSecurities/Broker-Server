package com.sangyunpark99.brokerserver.quote;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Quote(
        long epoch,
        long sequence,
        String symbol,
        BigDecimal price,
        LocalDateTime quotedAt
) {
}
