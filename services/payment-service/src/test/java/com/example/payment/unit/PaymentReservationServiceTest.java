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
 * PaymentReservationService 單元測試.
 */
@ExtendWith(MockitoExtension.class)
class PaymentReservationServiceTest {

    @Mock
    private PaymentReservationRepository repository;

    private PaymentReservationService service;

    @BeforeEach
    void setUp() {
        service = new PaymentReservationService(repository);
    }

    @Test
    @DisplayName("預留支付時應建立 RESERVED 狀態的預留記錄")
    void reserve_shouldCreateReservationWithReservedStatus() {
        // Given
        UUID orderId = UUID.randomUUID();
        String customerId = "CUST-001";
        Money amount = Money.twd(35000);

        when(repository.existsByOrderId(orderId)).thenReturn(false);
        when(repository.save(any(PaymentReservation.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        PaymentReservation result = service.reserve(orderId, customerId, amount);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isEqualTo(orderId);
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getAmount()).isEqualTo(amount);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.RESERVED);
    }

    @Test
    @DisplayName("重複預留時應返回既有的預留記錄 (冪等性)")
    void reserve_whenAlreadyExists_shouldReturnExisting() {
        // Given
        UUID orderId = UUID.randomUUID();
        String customerId = "CUST-001";
        Money amount = Money.twd(35000);

        PaymentReservation existing = PaymentReservation.create(
            orderId, customerId, amount
        );
        when(repository.existsByOrderId(orderId)).thenReturn(true);
        when(repository.findByOrderId(orderId))
            .thenReturn(Optional.of(existing));

        // When
        PaymentReservation result = service.reserve(orderId, customerId, amount);

        // Then
        assertThat(result.getOrderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("確認支付時應將狀態變更為 CONFIRMED")
    void confirm_shouldChangeStatusToConfirmed() {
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
        PaymentReservation result = service.confirm(orderId);

        // Then
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.CONFIRMED);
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
