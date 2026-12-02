package com.sangyunpark99.brokerserver.order.controller.dto;

import com.sangyunpark99.brokerserver.engine.OrderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BrokerOrderRequest(

        @NotNull
        @Positive
        Long orderId,

        @NotBlank
        String symbol,

        @NotNull
        @Positive
        Long quantity,

        @NotNull
        @Positive
        BigDecimal limitPrice,

        OrderType side
) {
    public OrderType sideOrBuy() {
        return side == null ? OrderType.BUY : side;
    }
}
