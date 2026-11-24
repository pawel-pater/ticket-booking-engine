package com.portfolio.ticketing.events.application.command.dto;

import java.time.Instant;
import java.util.UUID;

public record UpdateEventCommand(UUID id, String name, String description, String location, Instant eventDate, long version) {
}
