package com.sangyunpark99.brokerserver.engine;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Order {

    private final String symbol;

    private final OrderType orderType;

    private final long price;

    private int count;

    private final String orderId;

    private final LocalDateTime createdAt;

    public Order(String symbol, OrderType orderType, long price, int count, String orderId) {
        this.symbol = symbol;
        this.orderType = orderType;
        this.price = price;
        this.count = count;
        this.orderId = orderId;
        this.createdAt = LocalDateTime.now();
    }

    public void decreaseCount(int minusCount) {
        this.count -= minusCount;
    }
}
