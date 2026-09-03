package com.portfolio.ticketing.booking_engine.application.command.dto;

public record CancelReservationCommand(String reservationId, String requestingUserId) {}
