package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import jakarta.validation.constraints.*;

import java.time.Instant;

public record CreateEventRequest(
        @NotBlank(message = "name cannot be blank") String name,

        @NotBlank(message = "description cannot be blank") String description,

        @NotNull(message = "event date is required") @Future(message = "event date must be in the future") Instant eventDate,

        @Positive(message = "Total seats count must be greater than zero")
        @Max(value = 100000, message = "max value for totalSeatsCount is 100 000")
        long totalSeatsCount) {

}
