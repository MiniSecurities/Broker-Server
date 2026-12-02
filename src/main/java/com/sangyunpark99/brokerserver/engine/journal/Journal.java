package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CommandRecord;

import java.util.List;

public interface Journal {

    void append(CommandRecord command);

    default List<CommandRecord> readAll() {
        return List.of();
    }
}
