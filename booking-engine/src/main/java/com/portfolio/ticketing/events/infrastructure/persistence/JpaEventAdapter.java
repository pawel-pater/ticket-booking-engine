package com.portfolio.ticketing.events.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;

@Component
public class JpaEventAdapter implements EventRepository {
    private final SpringDataEventRepository repository;

    public JpaEventAdapter(SpringDataEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Event event) {
        EventEntity entity = new EventEntity(event.getId().value(), event.getStatus(), event.getEventDate(),
                event.getName(), event.getDescription(), event.getLocation(),
                event.getTotalSeatsCount(), event.getVersion());

        this.repository.save(entity);
    }

    @Override
    public Optional<Event> findById(EventId eventId) {
        return this.repository.findById(eventId.value())
                .map(entity -> Event.restore(
                        new EventId(entity.getId()),
                        entity.getStatus(),
                        entity.getEventDate(),
                        entity.getName(),
                        entity.getDescription(),
                        entity.getLocation(),
                        entity.getTotalSeatsCount(),
                        entity.getVersion()));
    }
}
