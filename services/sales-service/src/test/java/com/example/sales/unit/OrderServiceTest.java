package com.example.sales.unit;

import com.example.common.domain.Money;
import com.example.common.event.SagaEventType;
import com.example.sales.application.service.OrderService;
import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.model.Order;
import com.example.sales.domain.model.OrderStatus;
import com.example.sales.domain.port.OrderRepository;
import com.example.sales.domain.port.SagaEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * OrderService 單元測試.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private SagaEventRepository sagaEventRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
            orderRepository,
            sagaEventRepository
        );
    }

    @Test
    @DisplayName("建立訂單時應儲存訂單並記錄事件")
    void createOrder_shouldSaveOrderAndRecordEvent() {
        // Given
        String customerId = "CUST-001";
        String productId = "IPHONE-17";
        String productName = "iPhone 17";
        int quantity = 1;
        Money amount = Money.twd(35000);

        Order expectedOrder = Order.create(
            customerId, productId, productName, quantity, amount
        );
        when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
        when(sagaEventRepository.save(any(SagaEvent.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        Order result = orderService.createOrder(
            customerId, productId, productName, quantity, amount
        );

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);

        ArgumentCaptor<SagaEvent> eventCaptor =
            ArgumentCaptor.forClass(SagaEvent.class);
        verify(sagaEventRepository).save(eventCaptor.capture());
        SagaEvent savedEvent = eventCaptor.getValue();
        assertThat(savedEvent.getEventType())
            .isEqualTo(SagaEventType.ORDER_CREATED);
    }

    @Test
    @DisplayName("查詢訂單時應返回訂單詳情")
    void findOrder_shouldReturnOrderDetails() {
        // Given
        UUID orderId = UUID.randomUUID();
        Order expectedOrder = Order.create(
            "CUST-001", "IPHONE-17", "iPhone 17", 1, Money.twd(35000)
        );
        when(orderRepository.findById(orderId))
            .thenReturn(Optional.of(expectedOrder));

        // When
        Optional<Order> result = orderService.findOrder(orderId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCustomerId()).isEqualTo("CUST-001");
    }

    @Test
    @DisplayName("確認訂單時應更新狀態為已確認")
    void confirmOrder_shouldUpdateStatusToConfirmed() {
        // Given
        UUID orderId = UUID.randomUUID();
        Order order = Order.create(
            "CUST-001", "IPHONE-17", "iPhone 17", 1, Money.twd(35000)
        );
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
            .thenAnswer(inv -> inv.getArgument(0));
        when(sagaEventRepository.save(any(SagaEvent.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // When
        Order result = orderService.confirmOrder(orderId);

        // Then
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CONFIRMED);

        ArgumentCaptor<SagaEvent> eventCaptor =
            ArgumentCaptor.forClass(SagaEvent.class);
        verify(sagaEventRepository).save(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getEventType())
            .isEqualTo(SagaEventType.ORDER_CONFIRMED);
    }

    @Test
    @DisplayName("確認不存在的訂單時應拋出例外")
    void confirmOrder_whenOrderNotFound_shouldThrowException() {
        // Given
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> orderService.confirmOrder(orderId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("訂單不存在");
    }
}
