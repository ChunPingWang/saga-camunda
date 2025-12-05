package com.example.inventory.application.service;

import com.example.inventory.domain.model.InventoryReservation;
import com.example.inventory.domain.port.InventoryReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 庫存預留應用服務.
 */
@Service
@Transactional
public class InventoryReservationService {

    private static final Logger log =
        LoggerFactory.getLogger(InventoryReservationService.class);

    private final InventoryReservationRepository repository;

    public InventoryReservationService(
            InventoryReservationRepository repository
    ) {
        this.repository = repository;
    }

    public InventoryReservation reserve(
            UUID orderId,
            String productId,
            int quantity
    ) {
        log.info(
            "Reserving inventory for order: {}, product: {}, quantity: {}",
            orderId, productId, quantity
        );

        // 冪等性檢查
        if (repository.existsByOrderId(orderId)) {
            log.info("Inventory already reserved for order: {}", orderId);
            return repository.findByOrderId(orderId).orElseThrow();
        }

        InventoryReservation reservation = InventoryReservation.create(
            orderId, productId, quantity
        );
        InventoryReservation saved = repository.save(reservation);

        log.info("Inventory reserved: {}", saved.getReservationId());
        return saved;
    }

    public InventoryReservation confirm(UUID orderId) {
        log.info("Confirming inventory for order: {}", orderId);

        InventoryReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.confirm();
        InventoryReservation saved = repository.save(reservation);

        log.info("Inventory confirmed: {}", saved.getReservationId());
        return saved;
    }

    public InventoryReservation release(UUID orderId) {
        log.info("Releasing inventory for order: {}", orderId);

        InventoryReservation reservation = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "預留不存在: " + orderId
            ));

        reservation.release();
        InventoryReservation saved = repository.save(reservation);

        log.info("Inventory released: {}", saved.getReservationId());
        return saved;
    }
}
