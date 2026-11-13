package com.portfolio.ticketing.booking_engine.infrastructure.persistence.query;

import com.portfolio.ticketing.booking_engine.application.query.seat.SeatQueryRepository;
import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class SeatJdbcQueryRepository implements SeatQueryRepository {
    private final JdbcClient jdbcClient;

    public SeatJdbcQueryRepository(JdbcClient client) {
        this.jdbcClient = client;
    }

    @Override
    public List<SeatQueryResponseDto> getSeatsByEventId(UUID eventId) {
        String sql = """
                 SELECT id, seat_number, status\s
                 FROM seats\s
                 WHERE event_id = :eventId
                \s""";


        return jdbcClient.sql(sql).param("eventId", eventId.toString()).query(SeatQueryResponseDto.class).list();
    }

    @Override
    public List<SeatQueryResponseDto> getSeatsByReservationId(UUID reservationId) {
        String sql = """
                 SELECT id, seat_number, status\s
                 FROM seats\s
                 WHERE reservation_id = :reservationId
                \s""";


        return jdbcClient.sql(sql).param("reservationId", reservationId.toString()).query(SeatQueryResponseDto.class).list();
    }
}
