package com.example.inventory.infrastructure.persistence;

import com.example.inventory.domain.model.InventoryReservation;
import com.example.inventory.domain.port.InventoryReservationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 庫存預留 JPA 儲存庫實作.
 */
@Repository
public class JpaInventoryReservationRepository
        implements InventoryReservationRepository {

    private final SpringDataInventoryRepository springDataRepository;

    public JpaInventoryReservationRepository(
            SpringDataInventoryRepository springDataRepository
    ) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public InventoryReservation save(InventoryReservation reservation) {
        InventoryReservationJpaEntity entity = toEntity(reservation);
        InventoryReservationJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<InventoryReservation> findByOrderId(UUID orderId) {
        return springDataRepository.findByOrderId(orderId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByOrderId(UUID orderId) {
        return springDataRepository.existsByOrderId(orderId);
    }

    private InventoryReservationJpaEntity toEntity(
            InventoryReservation domain
    ) {
        InventoryReservationJpaEntity entity =
                new InventoryReservationJpaEntity();
        entity.setReservationId(domain.getReservationId());
        entity.setOrderId(domain.getOrderId());
        entity.setProductId(domain.getProductId());
        entity.setQuantity(domain.getQuantity());
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    private InventoryReservation toDomain(
            InventoryReservationJpaEntity entity
    ) {
        return new InventoryReservation.Builder()
                .reservationId(entity.getReservationId())
                .orderId(entity.getOrderId())
                .productId(entity.getProductId())
                .quantity(entity.getQuantity())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}

interface SpringDataInventoryRepository
        extends JpaRepository<InventoryReservationJpaEntity, UUID> {
    Optional<InventoryReservationJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
