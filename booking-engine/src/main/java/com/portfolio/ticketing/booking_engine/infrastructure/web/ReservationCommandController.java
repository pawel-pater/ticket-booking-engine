package com.portfolio.ticketing.booking_engine.infrastructure.web;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.ticketing.booking_engine.application.command.ReservationCommandService;
import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.CreateReservationRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationCommandController {
    private final ReservationCommandService reservationCommandService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createReservation(@RequestBody @Valid CreateReservationRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        Set<String> seatIds = request.seatIds().stream().map(element -> element.toString()).collect(Collectors.toSet());
        CreateReservationCommand command = new CreateReservationCommand(userId, request.eventId().toString(), seatIds);

        String reservationId = this.reservationCommandService.createReservation(command);
        return Map.of("reservationId", reservationId);
    }

    @PostMapping("/{reservationId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable UUID reservationId,
            @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        CancelReservationCommand command = new CancelReservationCommand(reservationId.toString(), userId);
        this.reservationCommandService.cancelReservation(command);
    }

    @PostMapping("/{reservationId}/pay")
    @ResponseStatus(HttpStatus.OK)
    public void payReservation(@PathVariable UUID reservationId,
            @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        PayReservationCommand command = new PayReservationCommand(reservationId.toString(), userId, Instant.now());
        this.reservationCommandService.payReservation(command);
    }
}
