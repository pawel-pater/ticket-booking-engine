package com.portfolio.ticketing.events.application.command;

import com.portfolio.ticketing.core.common.exception.ResourceNotFoundException;
import com.portfolio.ticketing.events.application.command.dto.UpdateEventCommand;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateEventHandler {
    private final EventRepository eventRepository;

    public UpdateEventHandler(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }


    @Transactional
    public void handle(UpdateEventCommand command) {
        Event foundEvent = eventRepository.findById(new EventId(command.id())).orElseThrow(() -> new ResourceNotFoundException("event", command.id()));

        foundEvent.update(command);

        eventRepository.save(foundEvent);
    }
}
