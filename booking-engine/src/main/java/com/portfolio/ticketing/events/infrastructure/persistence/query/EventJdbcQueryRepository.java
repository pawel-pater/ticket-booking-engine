package com.portfolio.ticketing.events.infrastructure.persistence.query;

import com.portfolio.ticketing.events.application.query.EventQueryRepository;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.ZoneOffset;
import java.util.*;

@Repository
class EventJdbcQueryRepository implements EventQueryRepository {
    private final JdbcClient jdbcClient;

    public EventJdbcQueryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public long count(EventQueryFilterDto filter) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM events WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        applyFilters(sql, params, filter);

        return jdbcClient.sql(sql.toString()).params(params).query(Long.class).single();
    }

    @Override
    public List<EventQueryResponseDto> findMany(EventQueryFilterDto filter, int limit, int offset) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, name, status, description, location, event_date, total_seats_count, created_at, updated_at, version FROM events WHERE 1=1 "
        );
        Map<String, Object> params = new HashMap<>();

        applyFilters(sql, params, filter);
        sql.append(" ORDER BY event_date DESC ");

        sql.append(" LIMIT :limit OFFSET :offset");
        params.put("limit", limit);
        params.put("offset", offset);

        return jdbcClient.sql(sql.toString())
                .params(params)
                .query(EventQueryResponseDto.class)
                .list();
    }

    public Optional<EventQueryResponseDto> findOne(UUID id) {
        String sql = "SELECT id, name, status, description, location, event_date, total_seats_count, created_at, updated_at, version FROM events WHERE id = :id";

        return jdbcClient.sql(sql)
                .param("id", id)
                .query(EventQueryResponseDto.class)
                .optional();
    }

    @Override
    public List<UUID> getEventIdListsByFilters(EventQueryFilterDto filter) {
        StringBuilder sql = new StringBuilder("SELECT id FROM events WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        applyFilters(sql, params, filter);

        return jdbcClient.sql(sql.toString()).params(params).query(UUID.class).list();
    }


    private void applyFilters(StringBuilder sql, Map<String, Object> params, EventQueryFilterDto filter) {
        if (filter.search() != null && !filter.search().isBlank()) {
            sql.append(" AND (name ILIKE :search OR description ILIKE :search OR location ILIKE :search)");
            params.put("search", "%" + filter.search().trim() + "%");
        }

        if (filter.status() != null && !filter.status().isBlank()) {
            sql.append(" AND status = :status");
            params.put("status", filter.status());
        }

        if (filter.dateFrom() != null) {
            sql.append(" AND event_date >= :dateFrom");
            params.put("dateFrom", filter.dateFrom().atOffset(ZoneOffset.UTC));
        }

        if (filter.dateTo() != null) {
            sql.append(" AND event_date < :dateTo");
            params.put("dateTo", filter.dateTo().atOffset(ZoneOffset.UTC));
        }
    }
}
