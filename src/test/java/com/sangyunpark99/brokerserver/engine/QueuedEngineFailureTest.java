package com.sangyunpark99.brokerserver.engine;

import com.sangyunpark99.brokerserver.engine.journal.DbJournal;
import com.sangyunpark99.brokerserver.engine.journal.JournalEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.sangyunpark99.brokerserver.engine.journal.Journal;
import com.sangyunpark99.brokerserver.engine.journal.JournalStateUnknownException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DisplayName("큐 엔진: 저널 저장 실패와 종료")
class QueuedEngineFailureTest {

    private static final String SYMBOL = "000660";

    @Autowired
    private JournalEntityRepository journalEntityRepository;

    private DbJournal dbJournal;

    @BeforeEach
    void setUp() {
        journalEntityRepository.deleteAllInBatch();
        dbJournal = new DbJournal(journalEntityRepository);
    }

    @AfterEach
    void tearDown() {
        journalEntityRepository.deleteAllInBatch();
    }

    private Order buy(String orderId, long price, int count) {
        return new Order(SYMBOL, OrderType.BUY, price, count, orderId);
    }

    private Order sell(String orderId, long price, int count) {
        return new Order(SYMBOL, OrderType.SELL, price, count, orderId);
    }

    private Journal failOnCall(int failAt, AtomicInteger calls) {
        return record -> {
            if (calls.incrementAndGet() == failAt) {
                throw new JournalStateUnknownException("테스트용 저장 실패", null);
            }
            dbJournal.append(record);
        };
    }

    private List<Long> savedSequences() {
        return dbJournal.readAll().stream().map(CommandRecord::sequence).toList();
    }

    @Test
    @DisplayName("저널 저장에 실패하면 요청은 예외를 받고 매칭은 일어나지 않는다")
    void rejectsWhenJournalFails() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        OrderBook orderBook = new OrderBook();
        QueuedEngine engine = new QueuedEngine(orderBook, failOnCall(2, calls));

        engine.order(sell("S-1", 10_000, 5));

        CompletionException e = assertThrows(CompletionException.class,
                () -> engine.order(buy("B-1", 10_000, 5)));
        assertInstanceOf(JournalStateUnknownException.class, e.getCause());

        engine.close();

        assertEquals(List.of(1L), savedSequences());
        assertTrue(orderBook.cancelOrder("S-1"), "S-1은 체결되지 않고 호가창에 남아 있어야 한다");
    }

    @Test
    @DisplayName("한 번 멈추면 저널이 정상이어도 다음 요청을 바로 거절한다")
    void rejectsImmediatelyAfterHalt() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        QueuedEngine engine = new QueuedEngine(new OrderBook(), failOnCall(1, calls));

        assertThrows(CompletionException.class, () -> engine.order(sell("S-1", 10_000, 5)));

        CompletionException e = assertThrows(CompletionException.class,
                () -> engine.order(sell("S-2", 10_000, 5)));
        assertInstanceOf(IllegalStateException.class, e.getCause());

        engine.close();

        assertEquals(1, calls.get(), "멈춘 뒤에는 저널을 다시 부르지 않아야 한다");
        assertTrue(savedSequences().isEmpty());
    }

    @Test
    @DisplayName("엔진을 닫은 뒤의 주문과 취소는 예외로 거절한다")
    void rejectsAfterClose() throws Exception {
        QueuedEngine engine = new QueuedEngine(new OrderBook(), dbJournal);

        engine.close();

        assertThrows(IllegalStateException.class, () -> engine.order(sell("S-1", 10_000, 5)));
        assertThrows(IllegalStateException.class, () -> engine.cancelOrder("S-1"));
    }
}
