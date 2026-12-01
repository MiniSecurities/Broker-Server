package com.sangyunpark99.brokerserver.engine;

public record CancelRecord(
        long sequence,
        String orderId
) implements CommandRecord{
}
