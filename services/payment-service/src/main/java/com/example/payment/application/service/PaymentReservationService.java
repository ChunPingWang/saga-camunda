package com.example.payment.application.service;

import com.example.common.domain.Money;
import com.example.payment.domain.model.PaymentReservation;
import com.example.payment.domain.port.PaymentReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 支付預留應用服務.
 */
@Service
@Transactional
public class PaymentReservationService {

    private static final Logger log =
        LoggerFactory.getLogger(PaymentReservationService.class);

    private final PaymentReservationRepository repository;

    public PaymentReservationService(PaymentReservationRepository repository) {
        this.repository = repository;
    }

    public PaymentReservation reserve(
            UUID orderId,
            String customerId,
            Money amount
    ) {
        log.info(
            "Reserving payment for order: {}, customer: {}, amount: {}",
            orderId, customerId, amount
        );

        // 冪等性檢查
        if (repository.existsByOrderId(orderId)) {
            log.info("Payment already reserved for order: {}", orderId);
            return repository.findByOrderId(orderId).orElseThrow();
        }

        PaymentReservation reservation = PaymentReservation.create(
            orderId, customerId, amount
        );
        PaymentReservation saved = repository.save(reservation);

        log.info("Payment reserved: {}", saved.getReservationId());
        return saved;
    }

    public PaymentReservation confirm(UUID orderId) {
        log.info("Confirming payment for order: {}", orderId);

        PaymentReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.confirm();
        PaymentReservation saved = repository.save(reservation);

        log.info("Payment confirmed: {}", saved.getReservationId());
        return saved;
    }

    public PaymentReservation release(UUID orderId) {
        log.info("Releasing payment for order: {}", orderId);

        PaymentReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.release();
        PaymentReservation saved = repository.save(reservation);

        log.info("Payment released: {}", saved.getReservationId());
        return saved;
    }
}
