package com.sangyunpark99.brokerserver.order.service;

import com.sangyunpark99.brokerserver.engine.MatchingEngine;
import com.sangyunpark99.brokerserver.engine.Order;
import com.sangyunpark99.brokerserver.engine.OrderType;
import com.sangyunpark99.brokerserver.engine.Trade;
import com.sangyunpark99.brokerserver.fill.Fill;
import com.sangyunpark99.brokerserver.fill.FillStatus;
import com.sangyunpark99.brokerserver.fill.repository.FillRepository;
import com.sangyunpark99.brokerserver.order.controller.dto.BrokerOrderRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderFillServiceTest {

    private final MatchingEngine matchingEngine = mock(MatchingEngine.class);
    private final FillRepository fillRepository = mock(FillRepository.class);
    private final OrderFillService service = new OrderFillService(matchingEngine, fillRepository);

    @SuppressWarnings("unchecked")
    private List<Fill> savedFills() {
        ArgumentCaptor<List<Fill>> saved = ArgumentCaptor.forClass(List.class);
        verify(fillRepository).saveAll(saved.capture());
        return saved.getValue();
    }

    @Test
    @DisplayName("주문을 엔진에 넘길 때 매수/매도, 가격, 수량, 주문 ID를 엔진 형식으로 바꾼다")
    void convertsRequestToEngineOrder() {
        when(matchingEngine.order(any())).thenReturn(List.of());

        service.accept(new BrokerOrderRequest(7L, "035720", 10L, new BigDecimal("100000.0000"), OrderType.SELL));

        ArgumentCaptor<Order> sent = ArgumentCaptor.forClass(Order.class);
        verify(matchingEngine).order(sent.capture());
        Order order = sent.getValue();
        assertThat(order.getOrderType()).isEqualTo(OrderType.SELL);
        assertThat(order.getPrice()).isEqualTo(100_000L);
        assertThat(order.getCount()).isEqualTo(10);
        assertThat(order.getOrderId()).isEqualTo("7");
    }

    @Test
    @DisplayName("체결이 없으면 Fill을 저장하지 않는다")
    void noTradeNoFill() {
        when(matchingEngine.order(any())).thenReturn(List.of());

        service.accept(new BrokerOrderRequest(7L, "035720", 10L, new BigDecimal("100000"), OrderType.BUY));

        verify(fillRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("체결 하나마다 매수 주문과 매도 주문의 Fill을 하나씩 SCHEDULED로 저장한다")
    void savesFillForBothSides() {
        when(matchingEngine.order(any())).thenReturn(List.of(
                new Trade("7", "3", 99_900L, 4),
                new Trade("7", "5", 100_000L, 6)));

        service.accept(new BrokerOrderRequest(7L, "035720", 10L, new BigDecimal("100000"), OrderType.BUY));

        List<Fill> fills = savedFills();
        assertThat(fills).hasSize(4);
        assertThat(fills).extracting(Fill::getOrderId).containsExactly(7L, 3L, 7L, 5L);
        assertThat(fills).extracting(Fill::getQuantity).containsExactly(4L, 4L, 6L, 6L);
        assertThat(fills).extracting(Fill::getPrice).usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("99900"), new BigDecimal("99900"), new BigDecimal("100000"), new BigDecimal("100000"));
        assertThat(fills).allSatisfy(fill -> assertThat(fill.getStatus()).isEqualTo(FillStatus.SCHEDULED));
        assertThat(fills).extracting(Fill::getFillId).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("소수점이 있는 가격은 거절한다")
    void rejectsFractionalPrice() {
        assertThatThrownBy(() -> service.accept(new BrokerOrderRequest(7L, "035720", 10L, new BigDecimal("100000.5"), OrderType.BUY)))
                .isInstanceOf(ArithmeticException.class);

        verify(matchingEngine, never()).order(any());
    }
}
