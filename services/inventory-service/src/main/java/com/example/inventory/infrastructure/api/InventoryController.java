package com.example.inventory.infrastructure.api;

import com.example.common.dto.ErrorResponse;
import com.example.inventory.application.service.InventoryReservationService;
import com.example.inventory.domain.model.InventoryReservation;
import com.example.inventory.domain.model.InventoryStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 庫存 REST 控制器.
 */
@RestController
@RequestMapping("/api/v1/reservations")
public class InventoryController {

    private static final Logger log =
        LoggerFactory.getLogger(InventoryController.class);

    private final InventoryReservationService inventoryService;

    public InventoryController(InventoryReservationService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryReservationResponse> reserve(
            @Valid @RequestBody ReserveInventoryRequest request
    ) {
        log.info("Reserving inventory for order: {}", request.orderId);

        InventoryReservation reservation = inventoryService.reserve(
            request.orderId,
            request.productId,
            request.quantity
        );

        return ResponseEntity.ok(
            InventoryReservationResponse.from(reservation)
        );
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<?> confirm(@PathVariable UUID orderId) {
        log.info("Confirming inventory for order: {}", orderId);

        try {
            InventoryReservation reservation = inventoryService.confirm(
                orderId
            );
            return ResponseEntity.ok(
                InventoryReservationResponse.from(reservation)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("NOT_FOUND", e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/release")
    public ResponseEntity<?> release(@PathVariable UUID orderId) {
        log.info("Releasing inventory for order: {}", orderId);

        try {
            InventoryReservation reservation = inventoryService.release(
                orderId
            );
            return ResponseEntity.ok(
                InventoryReservationResponse.from(reservation)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("NOT_FOUND", e.getMessage()));
        }
    }

    record ReserveInventoryRequest(
        @NotNull UUID orderId,
        @NotBlank String productId,
        @NotNull @Min(1) Integer quantity
    ) {}

    record InventoryReservationResponse(
        UUID reservationId,
        UUID orderId,
        String productId,
        int quantity,
        InventoryStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        static InventoryReservationResponse from(InventoryReservation r) {
            return new InventoryReservationResponse(
                r.getReservationId(),
                r.getOrderId(),
                r.getProductId(),
                r.getQuantity(),
                r.getStatus(),
                r.getCreatedAt(),
                r.getUpdatedAt()
            );
        }
    }
}
