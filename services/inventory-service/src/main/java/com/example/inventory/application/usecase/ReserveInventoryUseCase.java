package com.example.inventory.application.usecase;

import com.example.inventory.domain.model.InventoryReservation;

import java.util.UUID;

/**
 * 預留庫存使用案例介面.
 */
public interface ReserveInventoryUseCase {

    InventoryReservation execute(UUID orderId, String productId, int quantity);
}
