package com.example.payment.infrastructure.persistence;

import com.example.common.domain.Money;
import com.example.payment.domain.model.PaymentReservation;
import com.example.payment.domain.port.PaymentReservationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 支付預留 JPA 儲存庫實作.
 */
@Repository
public class JpaPaymentReservationRepository
        implements PaymentReservationRepository {

    private final SpringDataPaymentRepository springDataRepository;

    public JpaPaymentReservationRepository(
            SpringDataPaymentRepository springDataRepository
    ) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public PaymentReservation save(PaymentReservation reservation) {
        PaymentReservationJpaEntity entity = toEntity(reservation);
        PaymentReservationJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PaymentReservation> findByOrderId(UUID orderId) {
        return springDataRepository.findByOrderId(orderId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByOrderId(UUID orderId) {
        return springDataRepository.existsByOrderId(orderId);
    }

    private PaymentReservationJpaEntity toEntity(PaymentReservation domain) {
        PaymentReservationJpaEntity entity = new PaymentReservationJpaEntity();
        entity.setReservationId(domain.getReservationId());
        entity.setOrderId(domain.getOrderId());
        entity.setCustomerId(domain.getCustomerId());
        entity.setAmount(domain.getAmount().amount());
        entity.setCurrency(domain.getAmount().currency());
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    private PaymentReservation toDomain(PaymentReservationJpaEntity entity) {
        return new PaymentReservation.Builder()
                .reservationId(entity.getReservationId())
                .orderId(entity.getOrderId())
                .customerId(entity.getCustomerId())
                .amount(new Money(entity.getAmount(), entity.getCurrency()))
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}

interface SpringDataPaymentRepository
        extends JpaRepository<PaymentReservationJpaEntity, UUID> {
    Optional<PaymentReservationJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
