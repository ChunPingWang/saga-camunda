package com.example.payment.application.usecase;

import com.example.payment.domain.model.PaymentReservation;
import com.example.payment.domain.port.PaymentReservationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 釋放支付預留使用案例.
 */
@Component
public class ReleasePaymentUseCase {

    private final PaymentReservationRepository repository;

    public ReleasePaymentUseCase(PaymentReservationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PaymentReservation execute(UUID orderId) {
        PaymentReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.release();
        return repository.save(reservation);
    }
}
