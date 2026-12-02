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
        this.queue = new ArrayBlockingQueue<>(1000);
        this.queueEngineWorker = new QueueEngineWorker(queue, orderBook, journal);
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
}
