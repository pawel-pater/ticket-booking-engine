package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.time.Instant;

public record ExpireReservationCommand(String reservationId, Instant expirationTime) {
    
}
