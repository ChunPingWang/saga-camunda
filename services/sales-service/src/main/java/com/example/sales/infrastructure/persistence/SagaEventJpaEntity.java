package com.example.sales.infrastructure.persistence;

import com.example.common.event.SagaEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * SAGA 事件 JPA 實體.
 */
@Entity
@Table(name = "saga_events", indexes = {
    @Index(name = "idx_saga_events_order_id", columnList = "orderId"),
    @Index(name = "idx_saga_events_event_type", columnList = "eventType"),
    @Index(name = "idx_saga_events_timestamp", columnList = "timestamp")
})
public class SagaEventJpaEntity {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID eventId;

    @Column(nullable = false, columnDefinition = "UUID")
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SagaEventType eventType;

    @Column(nullable = false)
    private String sourceService;

    @Lob
    @Column
    private String payload;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public SagaEventJpaEntity() {
    }

    // Getters and Setters
    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public SagaEventType getEventType() {
        return eventType;
    }

    public void setEventType(SagaEventType eventType) {
        this.eventType = eventType;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
