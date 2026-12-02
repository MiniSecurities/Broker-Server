package com.sangyunpark99.brokerserver.engine;

import com.sangyunpark99.brokerserver.engine.journal.Journal;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;

public class QueuedEngine implements MatchingEngine, AutoCloseable {

    private final BlockingQueue<Command> queue;
    private final Thread workerThread;
    private final QueueEngineWorker queueEngineWorker;
    private volatile boolean closed;

    public QueuedEngine(OrderBook orderBook, Journal journal) {
        long lastSequence = replay(orderBook, journal.readAll());
        this.queue = new ArrayBlockingQueue<>(1000);
        this.queueEngineWorker = new QueueEngineWorker(queue, orderBook, journal, lastSequence);
        this.workerThread = new Thread(this.queueEngineWorker, "matching-engine-worker");
        workerThread.start();
    }

    @Override
    public List<Trade> order(Order order) {

        if(closed) {
            throw new IllegalStateException("매칭 엔진이 종료되었습니다.");
        }

        OrderCommand command = new OrderCommand(new CompletableFuture<List<Trade>>(), order);

        try {
            queue.put(command);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("주문을 큐에 넣지 못했습니다.", e);
        }

        return command.result().join();
    }

    @Override
    public boolean cancelOrder(String orderId) {

        if(closed) {
            throw new IllegalStateException("매칭 엔진이 종료되었습니다.");
        }

        CancelCommand command = new CancelCommand(new CompletableFuture<>(), orderId);

        try {
            queue.put(command);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("주문 취소를 큐에 넣지 못했습니다.", e);
        }

        return command.result().join();
    }

    @Override
    public void close() throws Exception {
        closed = true;
        workerThread.interrupt();
        try {
            workerThread.join(5_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static long replay(OrderBook orderBook, List<CommandRecord> records) {
        long expected = 1;

        for (CommandRecord record : records) {
            if (record.sequence() != expected) {
                throw new IllegalStateException("저널 번호가 이어지지 않아 호가창을 복구할 수 없습니다. 기대=" + expected + " 실제=" + record.sequence());
            }

            switch (record) {
                case OrderRecord o -> orderBook.order(o.toOrder());
                case CancelRecord c -> orderBook.cancelOrder(c.orderId());
            }

            expected++;
        }

        return expected - 1;
    }
}
