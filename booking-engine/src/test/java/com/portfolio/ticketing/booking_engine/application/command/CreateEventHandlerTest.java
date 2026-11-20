package com.portfolio.ticketing.booking_engine.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import com.portfolio.ticketing.core.common.EventCreatedDomainEvent;
import com.portfolio.ticketing.events.application.command.CreateEventHandler;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;

public class CreateEventHandlerTest {
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final CreateEventHandler handler = new CreateEventHandler(eventRepository, eventPublisher);

    @Test
    void shouldCreateEventSuccessfullyAndPublishIntegrationEvent() {
        CreateEventCommand command = new CreateEventCommand("Test Event", "Test Description","Test location", Instant.now(), 100000);

        UUID createdId = handler.handle(command);

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository, times(1)).save(captor.capture());

        Event savedEvent = captor.getValue();
        assertThat(savedEvent.getId().value()).isEqualTo(new EventId(createdId).value());
        assertThat(savedEvent.getName()).isEqualTo(command.name());
        assertThat(savedEvent.getDescription()).isEqualTo(command.description());
        assertThat(savedEvent.getLocation()).isEqualTo(command.location());
        assertThat(savedEvent.getTotalSeatsCount()).isEqualTo(command.totalSeatsCount());
        assertThat(savedEvent.getEventDate()).isEqualTo(command.eventDate());

        ArgumentCaptor<EventCreatedDomainEvent> integrationEventCaptor = ArgumentCaptor
                .forClass(EventCreatedDomainEvent.class);

        verify(eventPublisher, times(1)).publishEvent(integrationEventCaptor.capture());

        EventCreatedDomainEvent publishedEvent = integrationEventCaptor.getValue();
        assertThat(publishedEvent.eventId()).isEqualTo(createdId);
        assertThat(publishedEvent.capacity()).isEqualTo(command.totalSeatsCount());
    }
}
