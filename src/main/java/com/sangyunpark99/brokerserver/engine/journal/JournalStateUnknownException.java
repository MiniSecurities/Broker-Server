package com.sangyunpark99.brokerserver.engine.journal;

public class JournalStateUnknownException extends RuntimeException {
    public JournalStateUnknownException(String message, Throwable cause) {
        super(message);
    }
}
