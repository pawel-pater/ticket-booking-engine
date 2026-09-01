package com.portfolio.ticketing.booking_engine.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.portfolio.ticketing.booking_engine.application.command.ReservationCommandService;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;

@Configuration
public class BookingEngineConfiguration {

    @Bean
    public ReservationCommandService reservationApplicationService(ReservationRepository reservationAdapter,
            EventSeatRepository eventSeatAdapter) {
        return new ReservationCommandService(reservationAdapter, eventSeatAdapter);
    }
}
