package com.example.inventory.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 庫存預留聚合根.
 * 代表商品庫存預留記錄。
 */
public class InventoryReservation {

    private final UUID reservationId;
    private final UUID orderId;
    private final String productId;
    private final int quantity;
    private InventoryStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private InventoryReservation(Builder builder) {
        this.reservationId = builder.reservationId;
        this.orderId = builder.orderId;
        this.productId = builder.productId;
        this.quantity = builder.quantity;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public static InventoryReservation create(
            UUID orderId,
            String productId,
            int quantity
    ) {
        return new Builder()
                .reservationId(UUID.randomUUID())
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .status(InventoryStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public void confirm() {
        if (this.status != InventoryStatus.RESERVED) {
            throw new IllegalStateException(
                "無法確認庫存：目前狀態為 " + this.status
            );
        }
        this.status = InventoryStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void release() {
        if (this.status != InventoryStatus.RESERVED) {
            throw new IllegalStateException(
                "無法釋放庫存：目前狀態為 " + this.status
            );
        }
        this.status = InventoryStatus.RELEASED;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public UUID getReservationId() {
        return reservationId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public InventoryStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        InventoryReservation that = (InventoryReservation) o;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }

    public static class Builder {
        private UUID reservationId;
        private UUID orderId;
        private String productId;
        private int quantity;
        private InventoryStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder reservationId(UUID reservationId) {
            this.reservationId = reservationId;
            return this;
        }

        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder status(InventoryStatus status) {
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

        public InventoryReservation build() {
            Objects.requireNonNull(reservationId, "reservationId 不可為空");
            Objects.requireNonNull(orderId, "orderId 不可為空");
            Objects.requireNonNull(productId, "productId 不可為空");
            Objects.requireNonNull(status, "status 不可為空");
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity 必須大於 0");
            }
            return new InventoryReservation(this);
        }
    }
}
