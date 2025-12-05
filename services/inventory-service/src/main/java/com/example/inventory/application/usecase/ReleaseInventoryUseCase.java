package com.example.inventory.application.usecase;

import com.example.inventory.domain.model.InventoryReservation;
import com.example.inventory.domain.port.InventoryReservationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 釋放庫存預留使用案例.
 */
@Component
public class ReleaseInventoryUseCase {

    private final InventoryReservationRepository repository;

    public ReleaseInventoryUseCase(InventoryReservationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public InventoryReservation execute(UUID orderId) {
        InventoryReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.release();
        return repository.save(reservation);
    }
}
