package com.portfolio.ticketing.events.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.infrastructure.persistence.JpaEventAdapter;

@SpringBootTest
@Testcontainers
class JpaEventAdapterIntegrationTest {

    @ServiceConnection
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JpaEventAdapter adapter;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldSaveAndRestoreSuccessfully() {
        EventId eventId = new EventId(UUID.randomUUID());
        Instant eventDate = Instant.now();

        Event event = Event.restore(eventId, EventStatus.DRAFT, eventDate, "name", "description", "location",60L, null);

        adapter.save(event);

        Optional<Event> fetched = adapter.findById(eventId);

        assertThat(fetched).isPresent();
        assertThat(fetched.get().getId()).isEqualTo(eventId);
        assertThat(fetched.get().getStatus()).isEqualTo(EventStatus.DRAFT);
        assertThat(fetched.get().getEventDate()).isCloseTo(eventDate, within(1, ChronoUnit.MILLIS));
    }

    @Test
    void shoudThrowOptimisticLockingException() {
        EventId eventId = new EventId(UUID.randomUUID());
        Instant eventDate = Instant.now();

        Event event = Event.restore(eventId, EventStatus.DRAFT, eventDate, "name", "description", "location", 60L, null);

        adapter.save(event);

        Event fetchedThread1 = adapter.findById(eventId).get();
        Event fetchedThread2 = adapter.findById(eventId).get();

        fetchedThread1.publish();

        adapter.save(fetchedThread1);

        fetchedThread2.publish();

        assertThat(fetchedThread1.getStatus()).isEqualTo(EventStatus.PUBLISHED);
        assertThatThrownBy(() -> adapter.save(fetchedThread2))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

    }
}
