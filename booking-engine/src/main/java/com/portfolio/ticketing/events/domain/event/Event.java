package com.portfolio.ticketing.events.domain.event;

import com.portfolio.ticketing.events.application.command.dto.UpdateEventCommand;
import com.portfolio.ticketing.events.domain.event.exception.*;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * Domain Aggregate Root representing a bookable event.
 * Encapsulates all business invariants regarding event state transitions,
 * capacity limits, and seat reservations.
 */
@Getter
public class Event {
    private final EventId id;
    private EventStatus status;
    private Instant eventDate;
    private String name;
    private String description;
    private String location;
    private final long totalSeatsCount;
    private final Long version;

    Event(EventId id, EventStatus status, Instant eventDate, String name, String description, String location, long totalSeatsCount,
          Long version) {
        this.id = id;
        this.status = status;
        this.eventDate = eventDate;
        this.name = name;
        this.description = description;
        this.location = location;
        this.totalSeatsCount = totalSeatsCount;
        this.version = version;
    }

    /**
     * Factory method for creating a brand-new Event.
     * Initializes the event in a DRAFT state with all seats fully available.
     *
     * @param id              the unique identifier of the event
     * @param eventDate       when the event is scheduled
     * @param totalSeatsCount the maximum capacity of the event
     * @return a newly initialized Event instance
     * @throws EventValidationException if the provided capacity is zero or negative
     */
    public static Event create(EventId id,
                               Instant eventDate,
                               String name,
                               String description,
                               String location,
                               long totalSeatsCount) {

        if (id == null || id.value() == null) {
            throw new EventValidationException("event id must not be null");
        }
        if (eventDate == null) {
            throw new EventValidationException("event date must not be null");
        }

        requireNonBlank(name, "event name must not be blank");
        requireNonBlank(description, "event description must not be blank");
        requireNonBlank(location, "event location must not be blank");

        if (totalSeatsCount <= 0) {
            throw new EventValidationException("total seats must be greater than zero");
        }
        if (totalSeatsCount > 100_000) {
            throw new EventValidationException("total seats must not exceed 100000");
        }

        return new Event(
                id,
                EventStatus.DRAFT,
                eventDate,
                name,
                description,
                location,
                totalSeatsCount,
                null);
    }

    /**
     * Rehydrates an existing Event from the persistence layer.
     * Bypasses initial domain validations as the data is assumed to be
     * previously validated and consistent in the database.
     *
     * @param id              the unique identifier of the event
     * @param status          the current status of the event
     * @param eventDate       when the event is scheduled
     * @param name            the name of the event
     * @param description     the description of the event
     * @param location        the location of the event
     * @param totalSeatsCount the maximum capacity of the event
     * @param version         the optimistic locking version from the database
     * @return a restored Event instance ready for business operations
     */
    public static Event restore(EventId id, EventStatus status, Instant eventDate, String name, String description, String location,
                                Long totalSeatsCount, Long version) {
        return new Event(id, status, eventDate, name, description, location, totalSeatsCount, version);
    }

    /**
     * Transitions the event to the PUBLISHED state, allowing users to reserve
     * seats.
     *
     * @throws InvalidEventStatusTransitionException if the event is not currently in a DRAFT state
     */
    public void publish() {
        if (this.status != EventStatus.DRAFT) {
            throw new InvalidEventStatusTransitionException(this.status, EventStatus.PUBLISHED);
        }
        this.status = EventStatus.PUBLISHED;
    }

    /**
     * Cancels the event, preventing any further seat reservations.
     *
     * @throws InvalidEventStatusTransitionException if the event is not currently PUBLISHED
     */
    public void cancel() {
        if (this.status != EventStatus.PUBLISHED) {
            throw new InvalidEventStatusTransitionException(this.status, EventStatus.CANCELLED);
        }
        this.status = EventStatus.CANCELLED;
    }

    /**
     * Marks the event as completed (e.g., after the event date has passed).
     *
     * @throws InvalidEventStatusTransitionException if the event is not currently PUBLISHED
     */
    public void complete(Instant currentTime) {
        if (this.status != EventStatus.PUBLISHED) {
            throw new InvalidEventStatusTransitionException(this.status, EventStatus.COMPLETED);
        }

        if (currentTime.isBefore(this.eventDate)) {
            throw new EventNotYetStartedException(id);
        }

        this.status = EventStatus.COMPLETED;
    }

    public void assertCanAcceptReservations() {
        if (this.status != EventStatus.PUBLISHED) {
            throw new EventNotPublishedException();
        }
    }

    public void update(UpdateEventCommand command) {
        if (!Objects.equals(this.version, command.version())) {
            throw new EventVersionConflictException(this.id, this.version, command.version());
        }

        if (!this.status.equals(EventStatus.DRAFT)) {
            throw EventNotEditableException.cannotEditInStatus(this.id, this.status);
        }

        this.name = command.name();
        this.description = command.description();
        this.location = command.location();
        this.eventDate = command.eventDate();
    }

    private static void requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new EventValidationException(message);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        Event that = (Event) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
