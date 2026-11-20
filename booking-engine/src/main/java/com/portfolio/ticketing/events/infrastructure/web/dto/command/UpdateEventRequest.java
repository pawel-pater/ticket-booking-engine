package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import com.portfolio.ticketing.core.common.utils.TextNormalizer;
import com.portfolio.ticketing.events.application.command.dto.UpdateEventCommand;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

public record UpdateEventRequest(
        @Size(max = 255, message = "name cannot exceed 255 characters")
        @NotBlank(message = "name cannot be blank") String name,

        @Size(max = 2000, message = "description cannot exceed 2000 characters")
        @NotBlank(message = "description cannot be blank") String description,

        @Size(max = 255, message = "location cannot exceed 255 characters")
        @NotBlank(message = "location cannot be blank")
        String location,

        @NotNull(message = "event date is required") @Future(message = "event date must be in the future")
        Instant eventDate,

        @NotNull(message = "version is required")
        Long version
        )
{
        public UpdateEventCommand toCommand(UUID id) {
                return new UpdateEventCommand(
                        id,
                        TextNormalizer.trimOrNull(name),
                        TextNormalizer.trimOrNull(description),
                        TextNormalizer.trimOrNull(location),
                        eventDate,
                        version
                );
        }
}
