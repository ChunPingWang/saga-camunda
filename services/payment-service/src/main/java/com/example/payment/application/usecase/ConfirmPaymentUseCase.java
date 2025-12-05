package com.example.payment.application.usecase;

import com.example.payment.domain.model.PaymentReservation;

import java.util.UUID;

/**
 * 確認支付使用案例介面.
 */
public interface ConfirmPaymentUseCase {

    PaymentReservation execute(UUID orderId);
}
