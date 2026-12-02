package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CommandRecord;

import java.util.ArrayList;
import java.util.List;

public class InMemoryJournal implements Journal{

    private final ArrayList<CommandRecord> records;

    public InMemoryJournal() {
        this.records = new ArrayList<>();
    }

    @Override
    public void append(CommandRecord command) {
        records.add(command);
    }

    public List<CommandRecord> getRecords() {
        return List.copyOf(records);
    }

    @Override
    public List<CommandRecord> readAll() {
        return getRecords();
    }
}
