package com.portfolio.ticketing.booking_engine.domain;

import java.util.UUID;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatStatusException;

import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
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
        return new EventSeat(uuid, eventId, seatNumber, EventSeatStatus.AVAILABLE, null, null);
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

    public void unlock() {
        if (this.status == EventSeatStatus.AVAILABLE) return;

        this.status = EventSeatStatus.AVAILABLE;
        this.lockedByReservationId = null;
    }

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
}
