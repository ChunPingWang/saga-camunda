package com.example.sales.domain.model;

import com.example.common.domain.Money;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 訂單聚合根.
 * 代表一筆銷售交易，是 SAGA 流程的核心實體。
 */
public class Order {

    private final UUID orderId;
    private final String customerId;
    private final String productId;
    private final String productName;
    private final int quantity;
    private final Money amount;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String processInstanceId;

    private Order(Builder builder) {
        this.orderId = builder.orderId;
        this.customerId = builder.customerId;
        this.productId = builder.productId;
        this.productName = builder.productName;
        this.quantity = builder.quantity;
        this.amount = builder.amount;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.processInstanceId = builder.processInstanceId;
    }

    public static Order create(
            String customerId,
            String productId,
            String productName,
            int quantity,
            Money amount
    ) {
        return new Builder()
                .orderId(UUID.randomUUID())
                .customerId(customerId)
                .productId(productId)
                .productName(productName)
                .quantity(quantity)
                .amount(amount)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public void confirm() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "無法確認訂單：目前狀態為 " + this.status
            );
        }
        this.status = OrderStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "無法取消訂單：目前狀態為 " + this.status
            );
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancelByTimeout() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "無法逾時取消訂單：目前狀態為 " + this.status
            );
        }
        this.status = OrderStatus.CANCELLED_TIMEOUT;
        this.updatedAt = LocalDateTime.now();
    }

    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public UUID getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    public static class Builder {
        private UUID orderId;
        private String customerId;
        private String productId;
        private String productName;
        private int quantity;
        private Money amount;
        private OrderStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String processInstanceId;

        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder customerId(String customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public Builder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder processInstanceId(String processInstanceId) {
            this.processInstanceId = processInstanceId;
            return this;
        }

        public Order build() {
            Objects.requireNonNull(orderId, "orderId 不可為空");
            Objects.requireNonNull(customerId, "customerId 不可為空");
            Objects.requireNonNull(productId, "productId 不可為空");
            Objects.requireNonNull(productName, "productName 不可為空");
            Objects.requireNonNull(amount, "amount 不可為空");
            Objects.requireNonNull(status, "status 不可為空");
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity 必須大於 0");
            }
            return new Order(this);
        }
    }
}
