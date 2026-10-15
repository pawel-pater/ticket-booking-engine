package com.portfolio.ticketing.events.application.facade;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.booking_engine.application.port.EventBookingPort;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;

@Service
public class EventsFacade implements EventBookingPort {
    private final EventRepository eventRepository;

    public EventsFacade(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void assertEventCanAcceptReservations(EventId eventId) {
        com.portfolio.ticketing.events.domain.event.EventId internalEventId = new com.portfolio.ticketing.events.domain.event.EventId(
                eventId.value());

        Event event = eventRepository.findById(internalEventId)
                .orElseThrow(() -> new EventNotFoundException("event " + eventId.value() + " not found"));

        event.assertCanAcceptReservations();
    }
}
