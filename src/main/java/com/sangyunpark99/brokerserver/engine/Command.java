package com.sangyunpark99.brokerserver.engine;

public sealed interface Command permits OrderCommand, CancelCommand {
}
