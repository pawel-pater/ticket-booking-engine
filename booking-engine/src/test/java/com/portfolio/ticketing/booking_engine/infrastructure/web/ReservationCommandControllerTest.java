package com.portfolio.ticketing.booking_engine.infrastructure.web;

import com.portfolio.ticketing.booking_engine.application.command.CancelReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.CreateReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.application.command.PayReservationCommandHandler;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatEventMismatchException;
import com.portfolio.ticketing.core.common.exception.GlobalExceptionHandler;
import com.portfolio.ticketing.core.security.SecurityDevConfig;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import com.portfolio.ticketing.user_management.internal.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationCommandController.class)
@Import({SecurityDevConfig.class, GlobalExceptionHandler.class})
@SuppressWarnings("null")
public class ReservationCommandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateReservationCommandHandler createHandler;

    @MockitoBean
    private PayReservationCommandHandler payHandler;

    @MockitoBean
    private CancelReservationCommandHandler cancelHandler;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final String VALID_USER_ID = UUID.randomUUID().toString();

    private RequestPostProcessor withSecurityContext() { return request -> {
        SecurityUserContext principal = new SecurityUserContext(UUID.fromString(VALID_USER_ID), "email@gmail.com", UserRole.CUSTOMER.toString());

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );

        request = authentication(auth).postProcessRequest(request);

        return csrf().postProcessRequest(request);
        };
    }

    @Test
    void shouldCreateReservationAndReturn201() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID seatId = UUID.randomUUID();
        UUID expectedReservationId = UUID.randomUUID();

        String jsonPayload = """
                {
                  "eventId": "%s",
                  "seatIds": ["%s"]
                }
                """.formatted(eventId.toString(), seatId.toString());

        when(createHandler.handle(any())).thenReturn(expectedReservationId);

        mockMvc.perform(post("/api/v1/reservations")
                        .with(withSecurityContext())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationId").value(expectedReservationId.toString()));
    }

    @Test
    void shouldReturn400WhenValidationFails() throws Exception {
        String jsonPayload = """
                {
                  "eventId": null,
                  "seatIds": []
                }
                """;

        mockMvc.perform(post("/api/v1/reservations")
                        .with(withSecurityContext())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.invalidParams").exists());
    }

    @Test
    void shouldReturn409WhenDomainExceptionIsThrown() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID seatId = UUID.randomUUID();

        String jsonPayload = """
                {
                  "eventId": "%s",
                  "seatIds": ["%s"]
                }
                """.formatted(eventId.toString(), seatId.toString());

        when(createHandler.handle(any()))
                .thenThrow(new SeatEventMismatchException(new SeatId(seatId)));

        mockMvc.perform(post("/api/v1/reservations")
                        .with(withSecurityContext())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("CONFLICT"))
                .andExpect(jsonPath("$.detail").value(String.format("seat with id %s not belong to this event", seatId)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/v1/reservations",
            "/api/v1/reservations/123e4567-e89b-12d3-a456-426614174000/pay",
            "/api/v1/reservations/123e4567-e89b-12d3-a456-426614174000/cancel"
    })
    void shouldReturn401WhenRequestIsUnauthenticated(String endpoint) throws Exception {
        String jsonPayload = "{}";

        mockMvc.perform(post(endpoint)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldPayReservationAndReturn200() throws Exception {
        String reservationId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId)
                        .with(withSecurityContext()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCancelReservationAndReturn204() throws Exception {
        String reservationId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/cancel", reservationId)
                        .with(withSecurityContext()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn409WhenReservationIsExpired() throws Exception {
        UUID reservationId = UUID.randomUUID();

        doThrow(new ReservationExpiredException(new ReservationId(reservationId)))
                .when(payHandler).handle(any());

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId.toString())
                        .with(withSecurityContext()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("CONFLICT"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"pay", "cancel"})
    void shouldReturn400WhenReservationIdIsNotValidUuid(String action) throws Exception {
        String invalidUuid = "this-is-not-a-valid-uuid";

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/{action}", invalidUuid, action)
                        .with(withSecurityContext()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("INVALID_PARAMETER_TYPE"));
    }

    @Test
    void shouldReturn409WhenOptimisticLockingFails() throws Exception {
        String reservationId = UUID.randomUUID().toString();

        doThrow(new ObjectOptimisticLockingFailureException("Reservation", reservationId))
                .when(payHandler).handle(any());

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId)
                        .with(withSecurityContext()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("CONCURRENT_MODIFICATION"))
                .andExpect(jsonPath("$.detail")
                        .value("The resource was modified concurrently by another user. Please try again."));
    }

    @Test
    void shouldReturn403WhenUserIsNotOwner() throws Exception {
        UUID reservationId = UUID.randomUUID();

        doThrow(new ReservationOwnershipException())
                .when(cancelHandler).handle(any());

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/cancel", reservationId.toString())
                        .with(withSecurityContext()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("FORBIDDEN"));
    }

    @Test
    void shouldReturn404WhenReservationIsNotFound() throws Exception {
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        doThrow(new ReservationNotFoundException(reservationId))
                .when(payHandler).handle(any());

        mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId.value().toString())
                        .with(withSecurityContext()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("NOT_FOUND"));
    }

    @Test
    void shouldReturn400OnMalformedJson() throws Exception {
        String malformedJson = "{ \"eventId\": \"123e4567-e89b-12d3-a456-426614174000\", \"seatIds\": [ ";

        mockMvc.perform(post("/api/v1/reservations")
                        .with(withSecurityContext())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("MALFORMED_REQUEST"));
    }
}