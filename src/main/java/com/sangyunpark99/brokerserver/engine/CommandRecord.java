package com.sangyunpark99.brokerserver.engine;

public sealed interface CommandRecord permits OrderRecord, CancelRecord{
    long sequence();
}
