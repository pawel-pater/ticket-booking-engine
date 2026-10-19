package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;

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
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("seat " + seat.getSeatId() + " is already locked!");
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
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot unlock a sold event seat");
    }

    @Test
    void shouldThrowExceptionWhenSellingAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot sell event seat which is not locked");

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldThrowSeatStatusExceptionIfSeatIsAlreadySold() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId, "A1");
        seat.lockFor(reservationId, eventId);
        seat.sold(reservationId);

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot sell event seat which is already sold");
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
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot sell a locked seat that has no reservation ID assigned");
    }

    @Test
    public void shouldNotUnlockIfLockedByDifferentReservation() {
        Seat seat = Seat.create(new SeatId(UUID.randomUUID()), new EventId(UUID.randomUUID()), "A1");
        ReservationId originalReservationId = new ReservationId(UUID.randomUUID());
        seat.lockFor(originalReservationId, seat.getEventId());

        ReservationId differentReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.unlock(differentReservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot unlock a seat locked by a different reservation");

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
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot release a seat locked by a different reservation");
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
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("seat is locked by a different reservation");
    }

    @Test
    void shouldThrowExceptionWhenLockingSeatForDifferentEvent() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId seatEventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, seatEventId, "A1");

        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        EventId differentEventId = new EventId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.lockFor(reservationId, differentEventId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessageContaining(
                        "seat " + seatId.value() + " does not belong to this event " + differentEventId.value());

    }
}