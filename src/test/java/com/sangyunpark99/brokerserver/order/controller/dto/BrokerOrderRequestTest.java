package com.sangyunpark99.brokerserver.order.controller.dto;

import com.sangyunpark99.brokerserver.engine.OrderType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BrokerOrderRequestTest {

    @Test
    @DisplayName("side가 없으면 매수로 본다")
    void nullSideIsBuy() {
        BrokerOrderRequest request = new BrokerOrderRequest(1L, "AAPL", 10L, new BigDecimal("200"), null);

        assertThat(request.sideOrBuy()).isEqualTo(OrderType.BUY);
    }

    @Test
    @DisplayName("side가 있으면 그대로 쓴다")
    void sellSideIsSell() {
        BrokerOrderRequest request = new BrokerOrderRequest(1L, "AAPL", 10L, new BigDecimal("200"), OrderType.SELL);

        assertThat(request.sideOrBuy()).isEqualTo(OrderType.SELL);
    }
}
