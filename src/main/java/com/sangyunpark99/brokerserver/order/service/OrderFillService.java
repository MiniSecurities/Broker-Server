package com.sangyunpark99.brokerserver.order.service;

import com.sangyunpark99.brokerserver.engine.MatchingEngine;
import com.sangyunpark99.brokerserver.engine.Order;
import com.sangyunpark99.brokerserver.engine.Trade;
import com.sangyunpark99.brokerserver.fill.Fill;
import com.sangyunpark99.brokerserver.fill.repository.FillRepository;
import com.sangyunpark99.brokerserver.order.controller.dto.BrokerOrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderFillService {

    private final MatchingEngine matchingEngine;
    private final FillRepository fillRepository;

    public void accept(BrokerOrderRequest request) {
        Order order = new Order(
                request.symbol(),
                request.sideOrBuy(),
                request.limitPrice().longValueExact(),
                Math.toIntExact(request.quantity()),
                String.valueOf(request.orderId()));

        List<Trade> trades = matchingEngine.order(order);

        if (trades.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<Fill> fills = new ArrayList<>();
        for (Trade trade : trades) {
            BigDecimal price = BigDecimal.valueOf(trade.getPrice());
            fills.add(new Fill(UUID.randomUUID().toString(), Long.valueOf(trade.getBidOrderId()), trade.getCount(), price, now));
            fills.add(new Fill(UUID.randomUUID().toString(), Long.valueOf(trade.getAskOrderId()), trade.getCount(), price, now));
        }

        fillRepository.saveAll(fills);
    }
}
