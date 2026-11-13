package com.portfolio.ticketing.events.application.facade;

import com.portfolio.ticketing.booking_engine.application.port.EventBookingPort;
import com.portfolio.ticketing.events.application.query.EventQueryRepository;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EventsFacade implements EventBookingPort {
    private final EventRepository eventRepository;
    private final EventQueryRepository eventQueryRepository;

    public EventsFacade(EventRepository eventRepository, EventQueryRepository eventQueryRepository) {
        this.eventRepository = eventRepository;
        this.eventQueryRepository = eventQueryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void assertEventCanAcceptReservations(UUID eventId) {
        EventId internalEventId = new EventId(
                eventId);

        Event event = eventRepository.findById(internalEventId)
                .orElseThrow(() -> new EventNotFoundException(internalEventId));

        event.assertCanAcceptReservations();
    }

    @Override
    public List<UUID> getEventIdListsByFilters(Instant eventDateFrom, Instant eventDateTo) {
        EventQueryFilterDto filters = new EventQueryFilterDto(null, null, eventDateFrom, eventDateTo);
        return eventQueryRepository.getEventIdListsByFilters(filters);
    }

}
