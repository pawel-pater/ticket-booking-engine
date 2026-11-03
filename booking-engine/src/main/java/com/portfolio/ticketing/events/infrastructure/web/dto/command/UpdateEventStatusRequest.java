package com.portfolio.ticketing.events.infrastructure.web.dto.command;

import com.portfolio.ticketing.events.domain.event.EventStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateEventStatusRequest(@NotNull(message = "event status must be provided") EventStatus status) {

}
