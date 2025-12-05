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
 * 庫存釋放服務單元測試.
 */
@ExtendWith(MockitoExtension.class)
class ReleaseInventoryServiceTest {

    @Mock
    private InventoryReservationRepository repository;

    private InventoryReservationService service;

    @BeforeEach
    void setUp() {
        service = new InventoryReservationService(repository);
    }

    @Test
    @DisplayName("釋放庫存時應將狀態變更為 RELEASED")
    void release_shouldChangeStatusToReleased() {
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
        InventoryReservation result = service.release(orderId);

        // Then
        assertThat(result.getStatus()).isEqualTo(InventoryStatus.RELEASED);
    }

    @Test
    @DisplayName("釋放不存在的預留時應拋出例外")
    void release_whenNotFound_shouldThrowException() {
        // Given
        UUID orderId = UUID.randomUUID();
        when(repository.findByOrderId(orderId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.release(orderId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("預留不存在");
    }

    @Test
    @DisplayName("釋放已確認的庫存應拋出例外")
    void release_whenAlreadyConfirmed_shouldThrowException() {
        // Given
        UUID orderId = UUID.randomUUID();
        InventoryReservation reservation = InventoryReservation.create(
            orderId, "IPHONE-17", 1
        );
        reservation.confirm();
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(reservation));

        // When/Then
        assertThatThrownBy(() -> service.release(orderId))
            .isInstanceOf(IllegalStateException.class);
    }
}
