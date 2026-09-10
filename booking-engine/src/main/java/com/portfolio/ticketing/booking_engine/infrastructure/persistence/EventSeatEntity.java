package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.portfolio.ticketing.booking_engine.domain.EventSeatStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

@Entity
@Table(name = "event_seats")
@EntityListeners(AuditingEntityListener.class)
@Getter
public class EventSeatEntity {

    @Id
    private String id;
    private String eventId;
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private EventSeatStatus status;

    private String reservationId;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;

    protected EventSeatEntity() {
    };

    public EventSeatEntity(String id, String eventId, String seatNumber, EventSeatStatus status, String reservationId,
            Long version) {
        this.id = id;
        this.eventId = eventId;
        this.seatNumber = seatNumber;
        this.status = status;
        this.reservationId = reservationId;
        this.version = version;
    }

    public String getId() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof EventSeatEntity))
            return false;

        EventSeatEntity that = (EventSeatEntity) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
