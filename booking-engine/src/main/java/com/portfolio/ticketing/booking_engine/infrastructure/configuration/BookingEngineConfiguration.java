package com.portfolio.ticketing.booking_engine.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.portfolio.ticketing.booking_engine.application.command.CancelReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.CreateReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.ExpireReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.PayReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;

@Configuration
public class BookingEngineConfiguration {

    @Bean
    public CreateReservationCommandHandler createReservationCommandHandler(
            ReservationRepository reservationAdapter, SeatRepository SeatAdapter) {
        return new CreateReservationCommandHandler(reservationAdapter, SeatAdapter);
    }

    @Bean
    public PayReservationCommandHandler payReservationCommandHandler(
            ReservationRepository reservationAdapter, SeatRepository SeatAdapter) {
        return new PayReservationCommandHandler(reservationAdapter, SeatAdapter);
    }

    @Bean
    public CancelReservationCommandHandler cancelReservationCommandHandler(
            ReservationRepository reservationAdapter, SeatRepository SeatAdapter) {
        return new CancelReservationCommandHandler(reservationAdapter, SeatAdapter);
    }

    @Bean
    public ExpireReservationCommandHandler expireReservationCommandHandler(
            ReservationRepository reservationAdapter, SeatRepository SeatAdapter) {
        return new ExpireReservationCommandHandler(reservationAdapter, SeatAdapter);
    }
}
