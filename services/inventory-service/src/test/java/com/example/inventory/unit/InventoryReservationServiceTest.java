package com.example.inventory.unit;

import com.example.inventory.application.service.InventoryReservationService;
import com.example.inventory.domain.model.InventoryReservation;
import com.example.inventory.domain.model.InventoryStatus;
import com.example.inventory.domain.port.InventoryReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * InventoryReservationService 單元測試.
 */
@ExtendWith(MockitoExtension.class)
class InventoryReservationServiceTest {

    @Mock
    private InventoryReservationRepository repository;

    private InventoryReservationService service;

    @BeforeEach
    void setUp() {
        service = new InventoryReservationService(repository);
    }

    @Test
    @DisplayName("預留庫存時應建立 RESERVED 狀態的預留記錄")
    void reserve_shouldCreateReservationWithReservedStatus() {
        // Given
        UUID orderId = UUID.randomUUID();
        String productId = "IPHONE-17";
        int quantity = 1;

        when(repository.existsByOrderId(orderId)).thenReturn(false);
        when(repository.save(any(InventoryReservation.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        InventoryReservation result = service.reserve(
            orderId, productId, quantity
        );

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isEqualTo(orderId);
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getQuantity()).isEqualTo(quantity);
        assertThat(result.getStatus()).isEqualTo(InventoryStatus.RESERVED);
    }

    @Test
    @DisplayName("重複預留時應返回既有的預留記錄 (冪等性)")
    void reserve_whenAlreadyExists_shouldReturnExisting() {
        // Given
        UUID orderId = UUID.randomUUID();
        String productId = "IPHONE-17";
        int quantity = 1;

        InventoryReservation existing = InventoryReservation.create(
            orderId, productId, quantity
        );
        when(repository.existsByOrderId(orderId)).thenReturn(true);
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(existing));

        // When
        InventoryReservation result = service.reserve(
            orderId, productId, quantity
        );

        // Then
        assertThat(result.getOrderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("確認庫存時應將狀態變更為 CONFIRMED")
    void confirm_shouldChangeStatusToConfirmed() {
        // Given
        UUID orderId = UUID.randomUUID();
        InventoryReservation reservation = InventoryReservation.create(
            orderId, "IPHONE-17", 1
        );
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(reservation));
        when(repository.save(any(InventoryReservation.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        InventoryReservation result = service.confirm(orderId);

        // Then
        assertThat(result.getStatus()).isEqualTo(InventoryStatus.CONFIRMED);
    }

    @Test
    @DisplayName("確認不存在的預留時應拋出例外")
    void confirm_whenNotFound_shouldThrowException() {
        // Given
        UUID orderId = UUID.randomUUID();
        when(repository.findByOrderId(orderId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.confirm(orderId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("預留不存在");
    }
}
