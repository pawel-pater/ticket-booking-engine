package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatStatusException;

public class EventSeatTest {

    @Test
    void shouldLockAvailableSeat() {
        EventSeat seat = EventSeat.create("event-id-1", "A5");
        String reservationId = "reservation-id";

        seat.lockFor(reservationId);

        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(reservationId);
    }

    @Test
    void shouldThrowExceptionWhenLockingAlreadyLockedSeat() {
        EventSeat seat = EventSeat.create("event-id-1", "A5");

        String reservationId = "reservation-id";
        seat.lockFor(reservationId);

        String secondReservationId = "reservation-id-2";

        assertThatThrownBy(() -> seat.lockFor(secondReservationId)).isInstanceOf(EventSeatStatusException.class)
                .hasMessage("seat " + seat.getSeatId() + " is already locked!");
    }

    @Test
    void shouldUnlockLockedEventSeat() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        String userId = "user-id";
        EventSeat seat = EventSeat.create(eventId, seatNumber);

        seat.lockFor(userId);

        //when
        seat.unlock();

        //then
        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldReturnSoldEventSeat() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        String userId = "user-id";
        EventSeat seat = EventSeat.create(eventId, seatNumber);
        seat.lockFor(userId);
        seat.sold();

        // when
        seat.returnSeat();

        // then
        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldDoNothingWhenUnlockingAlreadyAvailableSeat() {
        EventSeat seat = EventSeat.create("event-id", "A-5"); 

        // when
        seat.unlock();

        // then
        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
    }

    @Test
    void shouldThrowExceptionWhenUnlockingSoldSeat() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        String userId = "user-id";
        EventSeat seat = EventSeat.create(eventId, seatNumber);
        seat.lockFor(userId);
        seat.sold();

        // when & then
        assertThatThrownBy(() -> seat.unlock())
                .isInstanceOf(EventSeatStatusException.class)
                .hasMessage("cannot unlock a sold event seat");
    }

    @Test
    void shouldThrowExceptionWhenSellingAvailableSeat() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        EventSeat seat = EventSeat.create(eventId, seatNumber);

        
        //when
        assertThatThrownBy(() -> seat.sold()).isInstanceOf(EventSeatStatusException.class).hasMessage("cannot sell event seat which is not locked");

        //then
        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }
    

    @Test
    void shouldThrowEventSeatStatusExceptionIfEventSeatIsAlreadySold() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        EventSeat seat = EventSeat.create(eventId, seatNumber);
        String userId = "user-id";
        seat.lockFor(userId);
        seat.sold();

        //when & then
        assertThatThrownBy(() -> seat.sold()).isInstanceOf(EventSeatStatusException.class).hasMessage("cannot sell event seat which is already sold");
    }

    @Test
    void shouldSellEventSeat() {
         // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        EventSeat seat = EventSeat.create(eventId, seatNumber);
         String userId = "user-id";
        seat.lockFor(userId);
        seat.sold();

        //then
        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.SOLD);
        assertThat(seat.getLockedByReservationId()).isNotEmpty();
    }

    @Test
    void shouldThrowExceptionWhenSellingLockedSeatWithoutReservationId() {
        // given
        EventSeat corruptedSeat = EventSeat.restore(
                "seat-id", 
                "event-id", 
                "A-5", 
                EventSeatStatus.LOCKED, 
                null,
                0L
        );

        // when & then
        assertThatThrownBy(() -> corruptedSeat.sold())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot sell a locked seat that has no reservation ID");
    }

    @Test
    void shouldThrowExceptionWhenReturningNotSoldSeat() {
        // given
        String eventId = "event-id";
        String seatNumber = "A-5";
        EventSeat seat = EventSeat.create(eventId, seatNumber);
        

        // when & then
        assertThatThrownBy(() -> seat.returnSeat())
                .isInstanceOf(EventSeatStatusException.class)
                .hasMessage("cannot return a seat that is not sold");
    }
}
