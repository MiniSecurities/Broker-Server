package com.sangyunpark99.brokerserver.engine;

import com.sangyunpark99.brokerserver.engine.journal.Journal;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

public class QueueEngineWorker implements Runnable{

    private long sequence;
    private boolean halted;
    private final BlockingQueue<Command> blockingQueue;
    private final MatchingEngine orderBook;
    private final Journal journal;

    public QueueEngineWorker(BlockingQueue<Command> blockingQueue, MatchingEngine orderBook, Journal journal, long lastSequence) {
        this.sequence = lastSequence;
        this.blockingQueue = blockingQueue;
        this.orderBook = orderBook;
        this.journal = journal;
    }

    @Override
    public void run() {
        while(true){
            try {
                Command command = blockingQueue.take();
                handle(command);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        rejectRemaining();
    }

    private void handle(Command command) {
        if(halted) {
            reject(command, new IllegalStateException("매칭 엔진이 멈춘 상태라 요청을 처리할 수 없습니다."));
            return;
        }

        long next = sequence + 1;

        try {
            switch(command) {
                case OrderCommand oc -> {
                    journal.append(OrderRecord.of(next, oc.order()));
                    sequence = next;
                    oc.result().complete(orderBook.order(oc.order()));
                }

                case CancelCommand cc -> {
                    journal.append(new CancelRecord(next, cc.orderId()));
                    sequence = next;
                    cc.result().complete(orderBook.cancelOrder(cc.orderId()));
                }
            }
        } catch (RuntimeException e) {
            halted = true;
            reject(command, e);
        }
    }

    private void reject(Command command, Throwable cause) {
        switch(command) {
            case OrderCommand oc -> oc.result().completeExceptionally(cause);
            case CancelCommand cc -> cc.result().completeExceptionally(cause);
        }
    }

    private void rejectRemaining() {
        List<Command> remaining = new ArrayList<>();
        blockingQueue.drainTo(remaining);

        for(Command command: remaining) {
            reject(command, new IllegalStateException("매칭 엔진이 종료되어 요청을 처리하지 못했습니다."));
        }
    }
}
