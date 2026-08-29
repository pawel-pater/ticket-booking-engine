package com.portfolio.ticketing.booking_engine.domain;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;

import lombok.Getter;

/*
 * Represents a seat for an event, which can be locked for a reservation.
 */
@Getter
public class EventSeat {
    private final String seatId;
    private final String eventId;
    private EventSeatStatus status;
    private String lockedByReservationId;

    public EventSeat(String seatId, String eventId, EventSeatStatus status) {
        this.seatId = seatId;
        this.eventId = eventId;
        this.status = status;
        this.lockedByReservationId = null;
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
    public void lockFor(String reservationId) throws EventSeatAlreadyLockedException {
        if (!this.getStatus().equals(EventSeatStatus.AVAILABLE))
            throw new EventSeatAlreadyLockedException("seat " + this.seatId + " is already locked!");

        this.status = EventSeatStatus.LOCKED;
        this.lockedByReservationId = reservationId;
    }
}
