package com.sangyunpark99.brokerserver.engine;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Trade {

    private final String bidOrderId;

    private final String askOrderId;

    private final long price;

    private final int count;

    private final LocalDateTime createdAt;

    public Trade(String bidOrderId, String askOrderId, long price, int count) {
        this.bidOrderId = bidOrderId;
        this.askOrderId = askOrderId;
        this.price = price;
        this.count = count;
        this.createdAt = LocalDateTime.now();
    }

    public static Trade create(OrderType type, String reqOrderId, String orderBookOrderId, long price, int count) {
        if(type.equals(OrderType.BUY)) {
            return new Trade(reqOrderId, orderBookOrderId, price, count);
        }

        return new Trade(orderBookOrderId, reqOrderId, price, count);
    }

}
