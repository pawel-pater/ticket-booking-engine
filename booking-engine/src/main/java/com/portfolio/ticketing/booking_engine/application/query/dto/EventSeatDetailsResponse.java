package com.portfolio.ticketing.booking_engine.application.query.dto;

import com.portfolio.ticketing.booking_engine.domain.EventSeatStatus;

public record EventSeatDetailsResponse(String id, String eventId, String seatNumber, EventSeatStatus status) {
}
