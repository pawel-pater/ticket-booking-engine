package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import jakarta.validation.constraints.*;

import java.time.Instant;

public record UpdateEventRequest(
        @NotBlank(message = "name cannot be blank")
        @Size(max = 255, message = "length of name must be less than 255")
        String name,

        @NotBlank(message = "description cannot be blank")
        @Size(max = 2000, message = "length of name must be less than 2000")
        String description,

        @NotNull(message = "event date is required") @Future(message = "event date must be in the future")
        Instant eventDate,

        @NotNull(message = "version is required")
        Long version
        )
{}
