package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import com.portfolio.ticketing.core.common.utils.TextNormalizer;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import jakarta.validation.constraints.*;

import java.time.Instant;

public record CreateEventRequest(
        @Size(max = 255, message = "name cannot exceed 255 characters")
        @NotBlank(message = "name cannot be blank") String name,

        @Size(max = 2000, message = "description cannot exceed 2000 characters")
        @NotBlank(message = "description cannot be blank") String description,

        @Size(max = 255, message = "location cannot exceed 255 characters")
        @NotBlank(message = "location cannot be blank")
        String location,

        @NotNull(message = "event date is required") @Future(message = "event date must be in the future") Instant eventDate,

        @Positive(message = "Total seats count must be greater than zero")
        @Max(value = 100000, message = "max value for totalSeatsCount is 100 000")
        long totalSeatsCount) {

        public CreateEventCommand toCommand() {
                return new CreateEventCommand(
                        TextNormalizer.trimOrNull(name),
                        TextNormalizer.trimOrNull(description),
                        TextNormalizer.trimOrNull(location),
                        eventDate,
                        totalSeatsCount
                );
        }
}
