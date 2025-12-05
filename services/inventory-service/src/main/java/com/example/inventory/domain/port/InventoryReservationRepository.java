package com.example.inventory.domain.port;

import com.example.inventory.domain.model.InventoryReservation;

import java.util.Optional;
import java.util.UUID;

/**
 * 庫存預留儲存庫埠介面.
 */
public interface InventoryReservationRepository {

    InventoryReservation save(InventoryReservation reservation);

    Optional<InventoryReservation> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
