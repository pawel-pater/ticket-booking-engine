package com.portfolio.ticketing.booking_engine.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.portfolio.ticketing.booking_engine.application.command.ReservationCommandService;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatStatusException;
import com.portfolio.ticketing.booking_engine.infrastructure.configuration.SecurityDevConfig;

@WebMvcTest(ReservationCommandController.class)
@Import(SecurityDevConfig.class)
@SuppressWarnings("null")
public class ReservationCommandControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ReservationCommandService commandService;

        @MockitoBean
        private JwtDecoder jwtDecoder;

        @Test
        void shouldCreateReservationAndReturn201() throws Exception {
                // given
                String eventId = UUID.randomUUID().toString();
                String seatId = UUID.randomUUID().toString();
                String expectedReservationId = UUID.randomUUID().toString();

                String jsonPayload = """
                                {
                                  "eventId": "%s",
                                  "seatIds": ["%s"]
                                }
                                """.formatted(eventId, seatId);

                when(commandService.createReservation(any())).thenReturn(expectedReservationId);

                // when & then
                mockMvc.perform(post("/api/v1/reservations")
                                .with(jwt().jwt(jwt -> jwt.subject("user-123")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.reservationId").value(expectedReservationId));
        }

        @Test
        void shouldReturn400WhenValidationFails() throws Exception {
                // given
                String jsonPayload = """
                                {
                                  "eventId": null,
                                  "seatIds": []
                                }
                                """;

                // when & then
                mockMvc.perform(post("/api/v1/reservations")
                                .with(jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        void shouldReturn400WhenDomainExceptionIsThrown() throws Exception {
                // given
                String eventId = UUID.randomUUID().toString();
                String seatId = UUID.randomUUID().toString();

                String jsonPayload = """
                                {
                                  "eventId": "%s",
                                  "seatIds": ["%s"]
                                }
                                """.formatted(eventId, seatId);

                when(commandService.createReservation(any()))
                                .thenThrow(new EventSeatStatusException(
                                                "some of the seats do not belong to the event"));

                // when & then
                mockMvc.perform(post("/api/v1/reservations")
                                .with(jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"))
                                .andExpect(jsonPath("$.message").value("some of the seats do not belong to the event"));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                        "/api/v1/reservations",
                        "/api/v1/reservations/123e4567-e89b-12d3-a456-426614174000/pay",
                        "/api/v1/reservations/123e4567-e89b-12d3-a456-426614174000/cancel"
        })
        void shouldReturn401WhenRequestIsUnauthenticated(String endpoint) throws Exception {
                // given
                String jsonPayload = "{}";

                // when & then
                mockMvc.perform(post(endpoint)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonPayload))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldPayReservationAndReturn200() throws Exception {
                // given
                String reservationId = UUID.randomUUID().toString();

                // when & then
                mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId)
                                .with(jwt().jwt(jwt -> jwt.subject("user-123"))))
                                .andExpect(status().isOk());
        }

        @Test
        void shouldCancelReservationAndReturn204() throws Exception {
                // given
                String reservationId = UUID.randomUUID().toString();

                // when & then
                mockMvc.perform(post("/api/v1/reservations/{reservationId}/cancel", reservationId)
                                .with(jwt().jwt(jwt -> jwt.subject("user-123"))))
                                .andExpect(status().isNoContent());
        }

        @Test
        void shouldReturn400WhenDomainExceptionIsThrownDuringPayment() throws Exception {
                // given
                String reservationId = UUID.randomUUID().toString();

                doThrow(new EventSeatStatusException("reservation is already expired"))
                                .when(commandService).payReservation(any());

                // when & then
                mockMvc.perform(post("/api/v1/reservations/{reservationId}/pay", reservationId)
                                .with(jwt().jwt(jwt -> jwt.subject("user-123"))))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"));
        }

        @ParameterizedTest
        @ValueSource(strings = { "pay", "cancel" })
        void shouldReturn400WhenReservationIdIsNotValidUuid(String action) throws Exception {
                // given
                String invalidUuid = "this-is-not-a-valid-uuid";

                // when & then
                mockMvc.perform(post("/api/v1/reservations/{reservationId}/{action}", invalidUuid, action)
                                .with(jwt().jwt(jwt -> jwt.subject("user-123"))))
                                .andExpect(status().isBadRequest());
        }
}
