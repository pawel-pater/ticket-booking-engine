package com.portfolio.ticketing.booking_engine.infrastructure.web;

import com.portfolio.ticketing.booking_engine.application.command.CancelReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.CreateReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.PayReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.command.CreateReservationRequest;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
                                               @AuthenticationPrincipal SecurityUserContext ctx) {


        Set<UUID> seatIds = request.seatIds();
        CreateReservationCommand command = new CreateReservationCommand(ctx.id(), request.eventId(), seatIds);

        UUID reservationId = this.createReservationCommandHandler.handle(command);
        return Map.of("reservationId", reservationId);
    }

    @PostMapping("/{reservationId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable UUID reservationId,
                                  @AuthenticationPrincipal SecurityUserContext ctx) {

        CancelReservationCommand command = new CancelReservationCommand(reservationId, ctx.id());
        this.cancelReservationCommandHandler.handle(command);
    }

    @PostMapping("/{reservationId}/pay")
    @ResponseStatus(HttpStatus.OK)
    public void payReservation(@PathVariable UUID reservationId,
                               @AuthenticationPrincipal SecurityUserContext ctx) {

        PayReservationCommand command = new PayReservationCommand(reservationId, ctx.id());
        this.payReservationCommandHandler.handle(command);
    }
}
