package com.portfolio.ticketing.events.application.command;

import java.util.UUID;

import com.portfolio.ticketing.events.domain.event.EventStatus;

public interface EventstatusHandler {
    EventStatus supportedStatus();

    void handle(UUID id);
}
