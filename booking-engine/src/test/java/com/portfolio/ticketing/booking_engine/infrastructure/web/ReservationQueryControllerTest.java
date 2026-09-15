package com.portfolio.ticketing.booking_engine.infrastructure.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.portfolio.ticketing.booking_engine.application.query.ReservationQueryService;
import com.portfolio.ticketing.booking_engine.application.query.dto.EventSeatDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.GetReservationsQuery;
import com.portfolio.ticketing.booking_engine.application.query.dto.PageResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationSummaryResponse;
import com.portfolio.ticketing.booking_engine.domain.EventSeatStatus;
import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.infrastructure.configuration.SecurityDevConfig;

@WebMvcTest(controllers = ReservationQueryController.class)
@Import(SecurityDevConfig.class)
public class ReservationQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationQueryService reservationQueryService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    public void shouldReturnReservationDetailsWhenFound() throws Exception {
        // given
        String reservationId = UUID.randomUUID().toString();
        String userId = "user123";

        ReservationDetailsResponse mockResponse = new ReservationDetailsResponse(
                reservationId,
                "event-1",
                List.of(
                        new EventSeatDetailsResponse("seat-1", "event-1", "A1",
                                EventSeatStatus.LOCKED),
                        new EventSeatDetailsResponse("seat-2", "event-1", "A2",
                                EventSeatStatus.LOCKED)),
                ReservationStatus.PENDING_PAYMENT,
                Instant.parse("2026-09-10T10:00:00Z"),
                Instant.parse("2026-09-10T10:10:00Z"),
                Instant.parse("2026-09-10T10:15:00Z"));

        when(reservationQueryService.getReservationDetails(reservationId, userId))
                .thenReturn(mockResponse);

        // when & then
        mockMvc.perform(get("/api/v1/reservations/{id}", reservationId)
                .with(jwt().jwt(builder -> builder.subject(userId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(reservationId))
                .andExpect(jsonPath("$.eventId").value("event-1"))
                .andExpect(jsonPath("$.seats[0].id").value("seat-1"))
                .andExpect(jsonPath("$.seats[0].seatNumber").value("A1"))
                .andExpect(jsonPath("$.seats[0].status").value("LOCKED"))
                .andExpect(jsonPath("$.seats[1].id").value("seat-2"))
                .andExpect(jsonPath("$.seats[1].seatNumber").value("A2"))
                .andExpect(jsonPath("$.seats[1].status").value("LOCKED"))
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"));
    }

    @Test
    public void shouldReturn404WhenReservationNotFound() throws Exception {
        // given
        String unknownId = "unknown-id";
        String userId = "user123";

        when(reservationQueryService.getReservationDetails(unknownId, userId))
                .thenThrow(new ReservationNotFoundException(unknownId));

        // when & then
        mockMvc.perform(get("/api/v1/reservations/{id}", unknownId)
                .with(jwt().jwt(builder -> builder.subject(userId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn403WhenUserDoesNotOwnReservation() throws Exception {
        // given
        String reservationId = UUID.randomUUID().toString();
        String maliciousUserId = "hacker-user";

        when(reservationQueryService.getReservationDetails(reservationId, maliciousUserId))
                .thenThrow(new ReservationOwnershipException("reservation not found for this user"));

        // when & then
        mockMvc.perform(get("/api/v1/reservations/{id}", reservationId)
                .with(jwt().jwt(builder -> builder.subject(maliciousUserId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void shouldReturn404WhenSeatIsMissingInDatabase() throws Exception {
        // given
        String reservationId = UUID.randomUUID().toString();
        String userId = "user123";

        when(reservationQueryService.getReservationDetails(reservationId, userId))
                .thenThrow(new EventSeatNotFoundException("seat not found"));

        // when & then
        mockMvc.perform(get("/api/v1/reservations/{id}", reservationId)
                .with(jwt().jwt(builder -> builder.subject(userId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn401WhenRequestIsUnauthenticated() throws Exception {
        // given
        String reservationId = UUID.randomUUID().toString();

        // when & then
        mockMvc.perform(get("/api/v1/reservations/{id}", reservationId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void shouldReturnPaginatedReservationsWhenValidRequest() throws Exception {
        // given
        String userId = "user123";

        ReservationSummaryResponse summary1 = new ReservationSummaryResponse(
                "res-1", "event-1", ReservationStatus.CONFIRMED, 2,
                Instant.parse("2026-09-10T10:00:00Z"), null, null);

        PageResponse<ReservationSummaryResponse> mockPageResponse = new PageResponse<>(
                List.of(summary1), 0, 20, 1, 1, true);

        when(reservationQueryService.getReservations(ArgumentMatchers.any(GetReservationsQuery.class)))
                .thenReturn(mockPageResponse);

        // when & then
        mockMvc.perform(get("/api/v1/reservations")
                .param("page", "0")
                .param("size", "20")
                .with(jwt().jwt(builder -> builder.subject(userId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reservationId").value("res-1"))
                .andExpect(jsonPath("$.content[0].eventId").value("event-1"))
                .andExpect(jsonPath("$.content[0].seatsCount").value(2))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    public void shouldReturn400WhenPaginationParametersAreInvalid() throws Exception {
        // given
        String userId = "user123";

        // when & then
        mockMvc.perform(get("/api/v1/reservations")
                .param("page", "-1")
                .param("size", "500")
                .with(jwt().jwt(builder -> builder.subject(userId)))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void shouldReturn401WhenFetchingListWithoutAuthentication() throws Exception {
        // when & then
        mockMvc.perform(get("/api/v1/reservations")
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
