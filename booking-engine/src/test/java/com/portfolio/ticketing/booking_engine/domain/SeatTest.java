package com.portfolio.ticketing.booking_engine.domain;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.InvalidSeatStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatCorruptedStateException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatEventMismatchException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatLockedByAnotherReservationException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SeatTest {

    @Test
    void shouldLockAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.lockFor(reservationId, eventId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(reservationId);
    }

    @Test
    void shouldThrowExceptionWhenLockingAlreadyLockedSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");

        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        seat.lockFor(reservationId, eventId);

        ReservationId secondReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.lockFor(secondReservationId, eventId))
                .isInstanceOf(InvalidSeatStatusTransitionException.class)
                .hasMessage(String.format("cannot change seat status from %s to %s", seat.getStatus(), SeatStatus.LOCKED));
    }

    @Test
    void shouldUnlockLockedSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");

        seat.lockFor(reservationId, eventId);
        seat.unlock(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldReleaseSoldSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");

        seat.lockFor(reservationId, eventId);
        seat.sold(reservationId);

        seat.release(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldDoNothingWhenUnlockingAlreadyAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.unlock(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }

    @Test
    void shouldThrowExceptionWhenUnlockingSoldSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        seat.lockFor(reservationId, eventId);
        seat.sold(reservationId);

        assertThatThrownBy(() -> seat.unlock(reservationId))
                .isInstanceOf(InvalidSeatStatusTransitionException.class)
                .hasMessage(String.format("cannot change seat status from %s to %s", seat.getStatus(), SeatStatus.AVAILABLE));
    }

    @Test
    void shouldThrowExceptionWhenSellingAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(InvalidSeatStatusTransitionException.class)
                .hasMessage(String.format("cannot change seat status from %s to %s", seat.getStatus(), SeatStatus.SOLD));

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldThrowInvalidSeatStatusTransitionExceptionIfSeatIsAlreadySold() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        seat.lockFor(reservationId, eventId);
        seat.sold(reservationId);

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(InvalidSeatStatusTransitionException.class)
                .hasMessage(String.format("cannot change seat status from %s to %s", seat.getStatus(), SeatStatus.SOLD));
    }

    @Test
    void shouldSellSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        seat.lockFor(reservationId, eventId);
        seat.sold(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.SOLD);
        assertThat(seat.getLockedByReservationId()).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenSellingLockedSeatWithoutReservationId() {
        Seat corruptedSeat = Seat.restore(
                new SeatId(UUID.randomUUID()),
                new EventId(UUID.randomUUID()),
                "A1",
                SeatStatus.LOCKED,
                null,
                null);

        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> corruptedSeat.sold(reservationId))
                .isInstanceOf(SeatCorruptedStateException.class)
                .hasMessageContaining(String.format("corrupted seat state critical error. Seat with id %s has status %s but does not have reservationId assigned", corruptedSeat.getSeatId().value(), corruptedSeat.getStatus()));
    }

    @Test
    public void shouldNotUnlockIfLockedByDifferentReservation() {
        Seat seat = Seat.create(new SeatId(UUID.randomUUID()), new EventId(UUID.randomUUID()), "A1");
        ReservationId originalReservationId = new ReservationId(UUID.randomUUID());
        seat.lockFor(originalReservationId, seat.getEventId());

        ReservationId differentReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.unlock(differentReservationId))
                .isInstanceOf(SeatLockedByAnotherReservationException.class)
                .hasMessage(String.format("seat %s is blocked by other reservation", seat.getSeatId().value().toString()));

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(originalReservationId);
    }

    @Test
    void shouldReleaseLockedSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");

        seat.lockFor(reservationId, eventId);

        seat.release(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldDoNothingWhenReleasingAlreadyAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.release(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldThrowExceptionWhenReleasingSeatLockedByDifferentReservation() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.lockFor(reservationId, eventId);

        ReservationId differentReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.release(differentReservationId))
                .isInstanceOf(SeatLockedByAnotherReservationException.class)
                .hasMessage(String.format("seat %s is blocked by other reservation", seat.getSeatId().value()));
    }

    @Test
    void shouldThrowExceptionWhenSellingSeatLockedByDifferentReservation() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId originalReservationId = new ReservationId(UUID.randomUUID());

        seat.lockFor(originalReservationId, eventId);

        ReservationId differentReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.sold(differentReservationId))
                .isInstanceOf(SeatLockedByAnotherReservationException.class)
                .hasMessage(String.format("seat %s is blocked by other reservation", seat.getSeatId().value()));
    }

    @Test
    void shouldThrowExceptionWhenLockingSeatForDifferentEvent() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId seatEventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, seatEventId, "A1");

        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        EventId differentEventId = new EventId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.lockFor(reservationId, differentEventId))
                .isInstanceOf(SeatEventMismatchException.class)
                .hasMessageContaining(
                        "seat with id " + seatId.value() + " not belong to this event");

    }
}