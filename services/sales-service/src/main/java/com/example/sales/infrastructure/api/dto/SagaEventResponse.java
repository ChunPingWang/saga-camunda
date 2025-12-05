package com.example.sales.infrastructure.api.dto;

import com.example.common.event.SagaEventType;
import com.example.sales.domain.event.SagaEvent;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * SAGA 事件回應 DTO.
 */
public record SagaEventResponse(
    UUID eventId,
    UUID orderId,
    SagaEventType eventType,
    String sourceService,
    String payload,
    LocalDateTime timestamp
) {
    public static SagaEventResponse from(SagaEvent event) {
        return new SagaEventResponse(
            event.getEventId(),
            event.getOrderId(),
            event.getEventType(),
            event.getSourceService(),
            event.getPayload(),
            event.getTimestamp()
        );
    }
}
