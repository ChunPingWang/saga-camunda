package com.example.payment.application.usecase;

import com.example.common.domain.Money;
import com.example.payment.domain.model.PaymentReservation;

import java.util.UUID;

/**
 * 預留支付使用案例介面.
 */
public interface ReservePaymentUseCase {

    PaymentReservation execute(UUID orderId, String customerId, Money amount);
}
