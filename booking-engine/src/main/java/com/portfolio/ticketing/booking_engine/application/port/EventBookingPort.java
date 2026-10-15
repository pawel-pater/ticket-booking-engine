package com.portfolio.ticketing.booking_engine.application.port;

import com.portfolio.ticketing.booking_engine.domain.shared.EventId;

public interface EventBookingPort {
    void assertEventCanAcceptReservations(EventId eventId);
}
