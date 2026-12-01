package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CommandRecord;

public interface Journal {

    void append(CommandRecord command);
}
