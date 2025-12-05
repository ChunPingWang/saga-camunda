package com.example.payment.domain.model;

import com.example.common.domain.Money;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 支付預留聚合根.
 * 代表信用卡額度預留記錄。
 */
public class PaymentReservation {

    private final UUID reservationId;
    private final UUID orderId;
    private final String customerId;
    private final Money amount;
    private PaymentStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private PaymentReservation(Builder builder) {
        this.reservationId = builder.reservationId;
        this.orderId = builder.orderId;
        this.customerId = builder.customerId;
        this.amount = builder.amount;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public static PaymentReservation create(
            UUID orderId,
            String customerId,
            Money amount
    ) {
        return new Builder()
                .reservationId(UUID.randomUUID())
                .orderId(orderId)
                .customerId(customerId)
                .amount(amount)
                .status(PaymentStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public void confirm() {
        if (this.status != PaymentStatus.RESERVED) {
            throw new IllegalStateException(
                "無法確認支付：目前狀態為 " + this.status
            );
        }
        this.status = PaymentStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void release() {
        if (this.status != PaymentStatus.RESERVED) {
            throw new IllegalStateException(
                "無法釋放支付：目前狀態為 " + this.status
            );
        }
        this.status = PaymentStatus.RELEASED;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public UUID getReservationId() {
        return reservationId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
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
        PaymentReservation that = (PaymentReservation) o;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }

    public static class Builder {
        private UUID reservationId;
        private UUID orderId;
        private String customerId;
        private Money amount;
        private PaymentStatus status;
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

        public Builder customerId(String customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder status(PaymentStatus status) {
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

        public PaymentReservation build() {
            Objects.requireNonNull(reservationId, "reservationId 不可為空");
            Objects.requireNonNull(orderId, "orderId 不可為空");
            Objects.requireNonNull(customerId, "customerId 不可為空");
            Objects.requireNonNull(amount, "amount 不可為空");
            Objects.requireNonNull(status, "status 不可為空");
            return new PaymentReservation(this);
        }
    }
}
