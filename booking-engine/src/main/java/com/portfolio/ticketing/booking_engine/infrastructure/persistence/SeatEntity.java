package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;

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
@Table(name = "seats")
@EntityListeners(AuditingEntityListener.class)
@Getter
public class SeatEntity {

    @Id
    private UUID id;
    private UUID eventId;
    private UUID reservationId;

    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatStatus status;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;

    protected SeatEntity() {
    };

    public SeatEntity(UUID id, UUID eventId, String seatNumber, UUID reservationId, SeatStatus status,
            Long version) {
        this.id = id;
        this.eventId = eventId;
        this.seatNumber = seatNumber;
        this.status = status;
        this.reservationId = reservationId;
        this.version = version;
    }

    public UUID getId() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SeatEntity))
            return false;

        SeatEntity that = (SeatEntity) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
