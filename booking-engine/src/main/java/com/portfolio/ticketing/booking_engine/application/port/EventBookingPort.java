package com.portfolio.ticketing.booking_engine.application.port;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EventBookingPort {
    void assertEventCanAcceptReservations(UUID eventId);

    List<UUID> getEventIdListsByFilters(Instant eventDateFrom, Instant eventDateTo);
}
