package com.sangyunpark99.brokerserver.engine;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public record OrderCommand(
        CompletableFuture<List<Trade>> result,
        Order order
) implements Command{
}
