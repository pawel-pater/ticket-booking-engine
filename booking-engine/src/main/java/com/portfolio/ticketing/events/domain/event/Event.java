package com.portfolio.ticketing.events.domain.event;

import java.time.Instant;

import com.portfolio.ticketing.events.domain.event.exception.EventNotEnoughSeatsException;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusException;
import com.portfolio.ticketing.events.domain.event.exception.EventValidationException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Domain Aggregate Root representing a bookable event.
 * Encapsulates all business invariants regarding event state transitions,
 * capacity limits, and seat reservations.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class Event {
    private final EventId id;
    private EventStatus status;
    private String name;
    private String description;
    private String location;
    private Instant eventDate;
    private long totalSeatsCount;
    private long availableSeatsCount;
    private Long version;

    /**
     * Factory method for creating a brand new Event.
     * Initializes the event in a DRAFT state with all seats fully available.
     *
     * @param id              the unique identifier of the event
     * @param name            the name or title of the event
     * @param description     details about the event
     * @param location        where the event takes place
     * @param eventDate       when the event is scheduled
     * @param totalSeatsCount the maximum capacity of the event
     * @return a newly initialized Event instance
     * @throws EventValidationException if the provided capacity is zero or negative
     */
    public static Event create(EventId id, String name, String description, String location,
            Instant eventDate,
            long totalSeatsCount) {

        if (totalSeatsCount <= 0) {
            throw new EventValidationException("total seats count must be greater than zero");
        }

        return new Event(
                id,
                EventStatus.DRAFT,
                name,
                description,
                location,
                eventDate,
                totalSeatsCount,
                totalSeatsCount,
                null);
    }

    /**
     * Rehydrates an existing Event from the persistence layer.
     * Bypasses initial domain validations as the data is assumed to be
     * previously validated and consistent in the database.
     *
     * @param id                  the unique identifier of the event
     * @param status              the current status of the event
     * @param name                the name or title of the event
     * @param description         details about the event
     * @param location            where the event takes place
     * @param eventDate           when the event is scheduled
     * @param totalSeatsCount     the maximum capacity of the event
     * @param availableSeatsCount the currently available seats
     * @param version             the optimistic locking version from the database
     * @return a restored Event instance ready for business operations
     */
    public static Event restore(EventId id, EventStatus status, String name, String description,
            String location, Instant eventDate, Long totalSeatsCount, Long availableSeatsCount, Long version) {
        return new Event(id, status, name, description, location, eventDate, totalSeatsCount,
                availableSeatsCount, version);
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

    /**
     * Attempts to reserve a specific number of seats for this event.
     * Decreases the available seats count if the business rules are satisfied.
     *
     * @param seatsCount the number of seats requested for reservation
     * @throws EventStatusException         if the event is not PUBLISHED
     * @throws EventValidationException     if the requested seat count is less than
     *                                      1
     * @throws EventNotEnoughSeatsException if there are not enough available seats
     *                                      remaining
     */
    public void reserveSeats(long seatsCount) {
        if (this.status != EventStatus.PUBLISHED) {
            throw new EventStatusException("only published events can reserve seats");
        }

        if (seatsCount < 1) {
            throw new EventValidationException("cannot reserve less seats than 1");
        }

        if (availableSeatsCount - seatsCount < 0) {
            throw new EventNotEnoughSeatsException("not enough available seats");
        }

        this.availableSeatsCount -= seatsCount;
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
