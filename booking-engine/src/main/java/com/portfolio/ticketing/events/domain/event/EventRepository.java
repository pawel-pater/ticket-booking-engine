package com.portfolio.ticketing.events.domain.event;

import java.util.Optional;

public interface EventRepository {
    void save(Event event);

    Optional<Event> findById(EventId eventId);
}
