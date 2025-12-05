package com.example.sales.infrastructure.api.dto;

import com.example.sales.domain.model.Order;
import com.example.sales.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 訂單回應 DTO.
 */
public record OrderResponse(
    UUID orderId,
    String customerId,
    String productId,
    String productName,
    int quantity,
    BigDecimal amount,
    OrderStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getOrderId(),
            order.getCustomerId(),
            order.getProductId(),
            order.getProductName(),
            order.getQuantity(),
            order.getAmount().amount(),
            order.getStatus(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
}
