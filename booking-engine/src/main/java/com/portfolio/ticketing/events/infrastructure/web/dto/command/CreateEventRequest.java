package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record CreateEventRequest(
        @NotBlank(message = "name cannot be blank") String name,

        @NotBlank(message = "description cannot be blank") String description,

        @NotNull(message = "event date is required") @Future(message = "event date must be in the future") Instant eventDate,

        @Positive(message = "Total seats count must be greater than zero") long totalSeatsCount) {

}
