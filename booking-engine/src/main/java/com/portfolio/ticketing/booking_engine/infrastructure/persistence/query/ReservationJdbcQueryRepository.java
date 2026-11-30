package com.portfolio.ticketing.booking_engine.infrastructure.persistence.query;

import com.portfolio.ticketing.booking_engine.application.query.reservation.ReservationQueryRepository;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationFlatDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryFilterDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQuerySimpleResponseDto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class ReservationJdbcQueryRepository implements ReservationQueryRepository {
    private final JdbcClient client;

    public ReservationJdbcQueryRepository(JdbcClient client) {
        this.client = client;
    }


    @Override
    public boolean isReservationOwnedByUserId(UUID reservationId, UUID userId) {
        String sql = """
                SELECT count(id) FROM reservations WHERE id = :reservationId AND user_id = :userId""";
        Integer count = client.sql(sql).param("userId", userId).param("reservationId", reservationId).query(Integer.class).single();

        return count > 0;
    }

    @Override
    public Optional<ReservationFlatDto> findOneById(UUID reservationId) {
        String sql = """
                 SELECT id, event_id, expired_at, status, created_at, updated_at\s
                 FROM reservations\s
                 WHERE id = :reservationId
                \s""";

        return client.sql(sql)
                .param("reservationId", reservationId)
                .query(ReservationFlatDto.class)
                .optional();
    }

    @Override
    public long countByFilters(ReservationQueryFilterDto appFilter, UUID userId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM reservations WHERE user_id = :userId");
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        applyFilters(sql, params, appFilter);


        return client.sql(sql.toString()).params(params).query(Long.class).single();

    }

    @Override
    public List<ReservationQuerySimpleResponseDto> findMany(ReservationQueryFilterDto filter, UUID userId, int limit, int offset) {
        StringBuilder sql = new StringBuilder("""
                SELECT r.id, r.event_id, r.expired_at, r.status, r.expired_at, r.created_at, r.updated_at,
                (SELECT COUNT(rs.seat_id) FROM reservations_seats rs WHERE rs.reservation_id =  r.id) AS seatsCount
                FROM reservations r\s
                where r.user_id = :userId""");

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        applyFilters(sql, params, filter);

        sql.append(" ORDER BY r.created_at DESC");

        sql.append(" LIMIT :limit OFFSET :offset");
        params.put("limit", limit);
        params.put("offset", offset);

        return client.sql(sql.toString()).params(params).query(ReservationQuerySimpleResponseDto.class).list();
    }

    private void applyFilters(StringBuilder sql, Map<String, Object> params, ReservationQueryFilterDto filter) {
        if (filter.status() != null && !filter.status().isBlank()) {
            sql.append(" AND status = :status");
            params.put("status", filter.status());
        }

        if (filter.eventIds() != null && !filter.eventIds().isEmpty()) {
            sql.append(" AND event_id IN(:eventIds)");
            params.put("eventIds", filter.eventIds());
        }
    }
}
