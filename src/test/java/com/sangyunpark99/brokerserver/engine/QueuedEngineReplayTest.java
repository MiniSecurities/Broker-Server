package com.sangyunpark99.brokerserver.engine;

import com.sangyunpark99.brokerserver.engine.journal.InMemoryJournal;
import com.sangyunpark99.brokerserver.engine.journal.Journal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("큐 엔진: 재시작 시 저널 재생")
class QueuedEngineReplayTest {

    private static final String SYMBOL = "035720";

    private Order buy(String orderId, long price, int count) {
        return new Order(SYMBOL, OrderType.BUY, price, count, orderId);
    }

    private Order sell(String orderId, long price, int count) {
        return new Order(SYMBOL, OrderType.SELL, price, count, orderId);
    }

    @Test
    @DisplayName("재시작하면 저널을 다시 읽어 호가창을 복구하고, 번호는 마지막 번호 다음부터 이어 간다")
    void restoresOrderBookAndContinuesSequence() throws Exception {
        InMemoryJournal journal = new InMemoryJournal();

        QueuedEngine before = new QueuedEngine(new OrderBook(), journal);
        before.order(sell("S-1", 10_000, 10));
        before.order(sell("S-2", 10_100, 5));
        before.cancelOrder("S-2");
        before.close();

        QueuedEngine after = new QueuedEngine(new OrderBook(), journal);
        List<Trade> trades = after.order(buy("B-1", 10_100, 10));
        after.close();

        assertEquals(1, trades.size());
        assertEquals("S-1", trades.getFirst().getAskOrderId());
        assertEquals(10_000L, trades.getFirst().getPrice());
        assertEquals(10, trades.getFirst().getCount());

        assertEquals(List.of(1L, 2L, 3L, 4L), journal.getRecords().stream().map(CommandRecord::sequence).toList());
    }

    @Test
    @DisplayName("저널 번호가 비어 있으면 엔진을 만들지 않는다")
    void failsWhenSequenceHasGap() {
        Journal journal = new Journal() {
            @Override
            public void append(CommandRecord command) {
            }

            @Override
            public List<CommandRecord> readAll() {
                return List.of(
                        new OrderRecord(1, SYMBOL, OrderType.SELL, 10_000, 10, "S-1"),
                        new OrderRecord(3, SYMBOL, OrderType.SELL, 10_100, 5, "S-2"));
            }
        };

        assertThrows(IllegalStateException.class, () -> new QueuedEngine(new OrderBook(), journal));
    }
}
