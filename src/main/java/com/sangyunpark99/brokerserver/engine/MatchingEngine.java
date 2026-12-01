package com.sangyunpark99.brokerserver.engine;

import java.util.List;

public interface MatchingEngine {

    List<Trade> order(Order order);

    boolean cancelOrder(String orderId);
}
