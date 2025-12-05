package com.example.sales.domain.event;

import com.example.common.event.SagaEventType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * SAGA 事件領域事件.
 * 記錄 SAGA 流程中的每個步驟，用於審計與追蹤。
 */
public class SagaEvent {

    private final UUID eventId;
    private final UUID orderId;
    private final SagaEventType eventType;
    private final String sourceService;
    private final String payload;
    private final LocalDateTime timestamp;

    private SagaEvent(Builder builder) {
        this.eventId = builder.eventId;
        this.orderId = builder.orderId;
        this.eventType = builder.eventType;
        this.sourceService = builder.sourceService;
        this.payload = builder.payload;
        this.timestamp = builder.timestamp;
    }

    public static SagaEvent create(
            UUID orderId,
            SagaEventType eventType,
            String sourceService,
            String payload
    ) {
        return new Builder()
                .eventId(UUID.randomUUID())
                .orderId(orderId)
                .eventType(eventType)
                .sourceService(sourceService)
                .payload(payload)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static SagaEvent create(
            UUID orderId,
            SagaEventType eventType,
            String sourceService
    ) {
        return create(orderId, eventType, sourceService, null);
    }

    // Getters
    public UUID getEventId() {
        return eventId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public SagaEventType getEventType() {
        return eventType;
    }

    public String getSourceService() {
        return sourceService;
    }

    public String getPayload() {
        return payload;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SagaEvent sagaEvent = (SagaEvent) o;
        return Objects.equals(eventId, sagaEvent.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    public static class Builder {
        private UUID eventId;
        private UUID orderId;
        private SagaEventType eventType;
        private String sourceService;
        private String payload;
        private LocalDateTime timestamp;

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder eventType(SagaEventType eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder sourceService(String sourceService) {
            this.sourceService = sourceService;
            return this;
        }

        public Builder payload(String payload) {
            this.payload = payload;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public SagaEvent build() {
            Objects.requireNonNull(eventId, "eventId 不可為空");
            Objects.requireNonNull(orderId, "orderId 不可為空");
            Objects.requireNonNull(eventType, "eventType 不可為空");
            Objects.requireNonNull(sourceService, "sourceService 不可為空");
            Objects.requireNonNull(timestamp, "timestamp 不可為空");
            return new SagaEvent(this);
        }
    }
}
