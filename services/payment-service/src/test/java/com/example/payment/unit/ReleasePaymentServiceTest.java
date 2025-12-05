package com.example.payment.unit;

import com.example.common.domain.Money;
import com.example.payment.application.service.PaymentReservationService;
import com.example.payment.domain.model.PaymentReservation;
import com.example.payment.domain.model.PaymentStatus;
import com.example.payment.domain.port.PaymentReservationRepository;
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
 * 支付釋放服務單元測試.
 */
@ExtendWith(MockitoExtension.class)
class ReleasePaymentServiceTest {

    @Mock
    private PaymentReservationRepository repository;

    private PaymentReservationService service;

    @BeforeEach
    void setUp() {
        service = new PaymentReservationService(repository);
    }

    @Test
    @DisplayName("釋放支付時應將狀態變更為 RELEASED")
    void release_shouldChangeStatusToReleased() {
        // Given
        UUID orderId = UUID.randomUUID();
        PaymentReservation reservation = PaymentReservation.create(
            orderId, "CUST-001", Money.twd(35000)
        );
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(reservation));
        when(repository.save(any(PaymentReservation.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        PaymentReservation result = service.release(orderId);

        // Then
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.RELEASED);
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
    @DisplayName("釋放已確認的支付應拋出例外")
    void release_whenAlreadyConfirmed_shouldThrowException() {
        // Given
        UUID orderId = UUID.randomUUID();
        PaymentReservation reservation = PaymentReservation.create(
            orderId, "CUST-001", Money.twd(35000)
        );
        reservation.confirm();
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(reservation));

        // When/Then
        assertThatThrownBy(() -> service.release(orderId))
            .isInstanceOf(IllegalStateException.class);
    }
}
