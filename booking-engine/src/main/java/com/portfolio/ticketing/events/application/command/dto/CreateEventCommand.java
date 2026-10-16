package com.portfolio.ticketing.events.application.command.dto;

import java.time.Instant;

public record CreateEventCommand(
        String name,
        String description,
        Instant eventDate,
        long totalSeatsCount) {

}
