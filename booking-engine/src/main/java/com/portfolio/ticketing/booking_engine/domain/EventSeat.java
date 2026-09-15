package com.portfolio.ticketing.booking_engine.domain;

import java.util.UUID;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatStatusException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents a seat for an event, which can be locked for a reservation.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class EventSeat {
    private final String seatId;
    private final String seatNumber;
    private final String eventId;
    private EventSeatStatus status;
    private String lockedByReservationId;
    private Long version;

    /**
     * Creates a new, available seat for the specified event.
     * 
     * @param eventId    the ID of the event
     * @param seatNumber the physical identifier (e.g., "A-12")
     * @return a new EventSeat
     */
    public static EventSeat create(String eventId, String seatNumber) {
        String uuid = UUID.randomUUID().toString();
        return new EventSeat(uuid, seatNumber, eventId, EventSeatStatus.AVAILABLE, null, null);
    }

    public static EventSeat restore(String id, String eventId, String seatNumber, EventSeatStatus status,
            String reservationId, Long version) {
        return new EventSeat(id, seatNumber, eventId, status, reservationId, version);
    }

    /**
     * change seat status to locked for a given reservation
     * It is a second life cycle for the seat after it has been created and is
     * initially available.
     * 
     * @param reservationId the ID of the reservation for which the seat is being
     *                      locked
     * @throws EventSeatAlreadyLockedException if the seat is already locked
     */
    public void lockFor(String reservationId) {
        if (this.status != EventSeatStatus.AVAILABLE)
            throw new EventSeatStatusException("seat " + this.seatId + " is already locked!");

        this.status = EventSeatStatus.LOCKED;
        this.lockedByReservationId = reservationId;
    }

    /**
     * Releases the seat back to the available pool.
     * This operation is idempotent - calling it on an already available seat has no
     * effect,
     * making it safe for eventual consistency mechanisms (e.g., message retries or
     * cron jobs).
     * Intended for abandoned or expired reservations, NOT for refunding purchased
     * tickets.
     * 
     * @throws EventSeatStatusException if the seat is already sold
     */
    public void unlock() {
        if (this.status == EventSeatStatus.AVAILABLE)
            return;
        if (this.status == EventSeatStatus.SOLD)
            throw new EventSeatStatusException("cannot unlock a sold event seat");

        this.status = EventSeatStatus.AVAILABLE;
        this.lockedByReservationId = null;
    }

    /**
     * Returns a fully sold seat back to the available pool.
     * This represents the business process of a ticket refund or event
     * cancellation.
     * Unlike {@link #unlock()}, this method strictly requires the seat to be in a
     * SOLD state.
     * 
     * @throws EventSeatStatusException if the seat is not currently sold
     */
    public void returnSeat() {
        if (this.status != EventSeatStatus.SOLD) {
            throw new EventSeatStatusException("cannot return a seat that is not sold");
        }

        this.status = EventSeatStatus.AVAILABLE;
        this.lockedByReservationId = null;
    }

    /**
     * Marks the seat as permanently sold, finalizing the reservation lifecycle.
     * Includes invariant protection to ensure a seat cannot be sold without being
     * previously locked by a valid reservation.
     * 
     * @throws EventSeatStatusException if the seat is not in a LOCKED state
     * @throws IllegalStateException    if data is corrupted (locked state without a
     *                                  reservation ID)
     */
    public void sold() {
        if (this.status == EventSeatStatus.AVAILABLE) {
            throw new EventSeatStatusException("cannot sell event seat which is not locked");
        }

        if (this.status == EventSeatStatus.SOLD) {
            throw new EventSeatStatusException("cannot sell event seat which is already sold");
        }

        if (this.lockedByReservationId == null || this.lockedByReservationId.isBlank()) {
            throw new IllegalStateException("cannot sell a locked seat that has no reservation ID assigned");
        }

        this.status = EventSeatStatus.SOLD;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        EventSeat that = (EventSeat) o;
        return seatId != null && seatId.equals(that.seatId);
    }

    @Override
    public int hashCode() {
        return seatId != null ? seatId.hashCode() : 0;
    }
}
