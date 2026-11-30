package com.portfolio.ticketing.events.application.command.dto;

import java.time.Instant;

public record CreateEventCommand(
        String name,
        String description,
        String location,
        Instant eventDate,
        long totalSeatsCount) {

}
