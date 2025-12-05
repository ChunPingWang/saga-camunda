package com.example.common.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 金額值物件.
 * 不可變物件，代表貨幣金額與幣別。
 */
public record Money(BigDecimal amount, String currency) {

    public static final String TWD = "TWD";

    public Money {
        Objects.requireNonNull(amount, "金額不可為空");
        Objects.requireNonNull(currency, "幣別不可為空");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("金額不可為負數");
        }
        if (currency.isBlank()) {
            throw new IllegalArgumentException("幣別不可為空白");
        }
    }

    public static Money twd(BigDecimal amount) {
        return new Money(amount, TWD);
    }

    public static Money twd(long amount) {
        return new Money(BigDecimal.valueOf(amount), TWD);
    }

    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money multiply(int quantity) {
        return new Money(
            this.amount.multiply(BigDecimal.valueOf(quantity)),
            this.currency
        );
    }

    public boolean isGreaterThan(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThanOrEqual(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) <= 0;
    }

    private void validateSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "幣別不一致: " + this.currency + " vs " + other.currency
            );
        }
    }
}
