package com.example.inventory.application.usecase;

import com.example.inventory.domain.model.InventoryReservation;

import java.util.UUID;

/**
 * 確認庫存使用案例介面.
 */
public interface ConfirmInventoryUseCase {

    InventoryReservation execute(UUID orderId);
}
