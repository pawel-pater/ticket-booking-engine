package com.portfolio.ticketing.booking_engine.infrastructure.web;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.ticketing.booking_engine.application.command.CancelReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.CreateReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.PayReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.CreateReservationRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationCommandController {
    private final PayReservationCommandHandler payReservationCommandHandler;
    private final CreateReservationCommandHandler createReservationCommandHandler;
    private final CancelReservationCommandHandler cancelReservationCommandHandler;

    public ReservationCommandController(PayReservationCommandHandler payReservationCommandHandler,
            CreateReservationCommandHandler createReservationCommandHandler,
            CancelReservationCommandHandler cancelReservationCommandHandler) {
        this.payReservationCommandHandler = payReservationCommandHandler;
        this.createReservationCommandHandler = createReservationCommandHandler;
        this.cancelReservationCommandHandler = cancelReservationCommandHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> createReservation(@RequestBody @Valid CreateReservationRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Set<UUID> seatIds = request.seatIds();
        CreateReservationCommand command = new CreateReservationCommand(userId, request.eventId(), seatIds);

        UUID reservationId = this.createReservationCommandHandler.handle(command);
        return Map.of("reservationId", reservationId);
    }

    @PostMapping("/{reservationId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable UUID reservationId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());

        CancelReservationCommand command = new CancelReservationCommand(reservationId, userId);
        this.cancelReservationCommandHandler.handle(command);
    }

    @PostMapping("/{reservationId}/pay")
    @ResponseStatus(HttpStatus.OK)
    public void payReservation(@PathVariable UUID reservationId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());

        PayReservationCommand command = new PayReservationCommand(reservationId, userId, Instant.now());
        this.payReservationCommandHandler.handle(command);
    }
}
