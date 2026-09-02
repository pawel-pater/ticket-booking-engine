package com.portfolio.ticketing.booking_engine.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents a reservation for event seats.
 * Change status to confirmed is allowed when payment was done before expiration
 * time (15 minutes)
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class Reservation {
    private final String reservationId;
    private final String userId;
    private final String eventId;
    private final List<String> eventSeatIds;
    private final Instant expiredAt;
    private ReservationStatus status;
    private Long version;

    /**
     * method for creating a first cycle of life for reservation
     * add 15 minutes to expiration time
     */
    public static Reservation create(String userId, String eventId, List<String> eventSeatIds, Instant now) {
        String id = UUID.randomUUID().toString();
        Instant expiredAt = now.plus(15, ChronoUnit.MINUTES);

        return new Reservation(id, userId, eventId, eventSeatIds, expiredAt, ReservationStatus.PENDING_PAYMENT, null);
    }

    public static Reservation restore(String id, String userId, String eventId, List<String> seatIds, Instant expiredAt,
            ReservationStatus status, Long version) {
        return new Reservation(id, userId, eventId, seatIds, expiredAt, status, version);
    }

    /**
     * confirm reservation when payment was done
     * 
     * @param requestingUserId ID of user who want to confirm a reservation
     * @param paymentTime the payment time
     * 
     * @throws ReservationExpiredException if the reservation expired
     * @throws ReservationOwnershipException if user is not the owner of reservation
     */
    public void confirm(String requestingUserId, Instant paymentTime) throws ReservationExpiredException {
        if (!this.userId.equals(requestingUserId)) {
             throw new ReservationOwnershipException("user " + requestingUserId + " is not the owner of reservation " + this.reservationId);
        }
           
        if (paymentTime.isAfter(this.getExpiredAt())) {
            throw new ReservationExpiredException("reservation " + this.reservationId + " expired");
        }

        this.status = ReservationStatus.CONFIRMED;
    }
}
