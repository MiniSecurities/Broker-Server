package com.sangyunpark99.brokerserver.engine;

import java.util.concurrent.CompletableFuture;

public record CancelCommand(
        CompletableFuture<Boolean> result,
        String orderId
) implements Command{
}
