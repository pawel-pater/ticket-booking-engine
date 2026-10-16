package com.portfolio.ticketing.events.domain.event;

import java.time.Instant;

import com.portfolio.ticketing.events.domain.event.exception.EventStatusException;
import com.portfolio.ticketing.events.domain.event.exception.EventValidationException;

import lombok.Getter;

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
    private long totalSeatsCount;
    private Long version;

    Event(EventId id, EventStatus status, Instant eventDate, String name, String description, long totalSeatsCount,
            Long version) {
        this.id = id;
        this.status = status;
        this.eventDate = eventDate;
        this.name = name;
        this.description = description;
        this.totalSeatsCount = totalSeatsCount;
        this.version = version;
    }

    /**
     * Factory method for creating a brand new Event.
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
            long totalSeatsCount) {

        if (totalSeatsCount <= 0) {
            throw new EventValidationException("total seats count must be greater than zero");
        }

        return new Event(
                id,
                EventStatus.DRAFT,
                eventDate,
                name,
                description,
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
     * @param totalSeatsCount the maximum capacity of the event
     * @param version         the optimistic locking version from the database
     * @return a restored Event instance ready for business operations
     */
    public static Event restore(EventId id, EventStatus status, Instant eventDate, String name, String description,
            Long totalSeatsCount, Long version) {
        return new Event(id, status, eventDate, name, description, totalSeatsCount, version);
    }

    /**
     * Transitions the event to the PUBLISHED state, allowing users to reserve
     * seats.
     *
     * @throws EventStatusException if the event is not currently in a DRAFT state
     */
    public void publish() {
        if (this.status != EventStatus.DRAFT) {
            throw new EventStatusException("only draft events can be published");
        }
        this.status = EventStatus.PUBLISHED;
    }

    /**
     * Cancels the event, preventing any further seat reservations.
     *
     * @throws EventStatusException if the event is not currently PUBLISHED
     */
    public void cancel() {
        if (this.status != EventStatus.PUBLISHED) {
            throw new EventStatusException("only published events can be cancelled");
        }
        this.status = EventStatus.CANCELLED;
    }

    /**
     * Marks the event as completed (e.g., after the event date has passed).
     *
     * @throws EventStatusException if the event is not currently PUBLISHED
     */
    public void complete(Instant currentTime) {
        if (this.status != EventStatus.PUBLISHED) {
            throw new EventStatusException("only published events can be completed");
        }

        if (currentTime.isBefore(this.eventDate)) {
            throw new EventValidationException("cannot complete an event before it starts");
        }

        this.status = EventStatus.COMPLETED;
    }

    public void assertCanAcceptReservations() {
        if (this.status != EventStatus.PUBLISHED) {
            throw new EventStatusException("only published events can accept reservations");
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
