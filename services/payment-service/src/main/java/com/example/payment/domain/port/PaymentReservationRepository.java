package com.example.payment.domain.port;

import com.example.payment.domain.model.PaymentReservation;

import java.util.Optional;
import java.util.UUID;

/**
 * 支付預留儲存庫埠介面.
 */
public interface PaymentReservationRepository {

    PaymentReservation save(PaymentReservation reservation);

    Optional<PaymentReservation> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
