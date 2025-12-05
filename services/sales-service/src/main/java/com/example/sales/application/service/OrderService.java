package com.example.sales.application.service;

import com.example.common.domain.Money;
import com.example.common.event.SagaEventType;
import com.example.sales.application.usecase.CreateOrderUseCase;
import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.model.Order;
import com.example.sales.domain.port.OrderRepository;
import com.example.sales.domain.port.SagaEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 訂單應用服務.
 * 協調訂單相關的業務操作。
 */
@Service
@Transactional
public class OrderService implements CreateOrderUseCase {

    private static final String SALES_SERVICE = "sales-service";

    private final OrderRepository orderRepository;
    private final SagaEventRepository sagaEventRepository;

    public OrderService(
            OrderRepository orderRepository,
            SagaEventRepository sagaEventRepository
    ) {
        this.orderRepository = orderRepository;
        this.sagaEventRepository = sagaEventRepository;
    }

    @Override
    public Order execute(
            String customerId,
            String productId,
            String productName,
            int quantity,
            Money amount
    ) {
        return createOrder(customerId, productId, productName, quantity, amount);
    }

    public Order createOrder(
            String customerId,
            String productId,
            String productName,
            int quantity,
            Money amount
    ) {
        Order order = Order.create(
            customerId, productId, productName, quantity, amount
        );
        Order savedOrder = orderRepository.save(order);

        SagaEvent event = SagaEvent.create(
            savedOrder.getOrderId(),
            SagaEventType.ORDER_CREATED,
            SALES_SERVICE
        );
        sagaEventRepository.save(event);

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Optional<Order> findOrder(UUID orderId) {
        return orderRepository.findById(orderId);
    }

    @Transactional(readOnly = true)
    public List<SagaEvent> getOrderEvents(UUID orderId) {
        return sagaEventRepository.findByOrderId(orderId);
    }

    public Order confirmOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "訂單不存在: " + orderId
            ));

        order.confirm();
        Order savedOrder = orderRepository.save(order);

        SagaEvent event = SagaEvent.create(
            orderId,
            SagaEventType.ORDER_CONFIRMED,
            SALES_SERVICE
        );
        sagaEventRepository.save(event);

        return savedOrder;
    }

    public Order cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "訂單不存在: " + orderId
            ));

        order.cancel();
        Order savedOrder = orderRepository.save(order);

        SagaEvent event = SagaEvent.create(
            orderId,
            SagaEventType.ORDER_CANCELLED,
            SALES_SERVICE
        );
        sagaEventRepository.save(event);

        return savedOrder;
    }

    public void setProcessInstanceId(UUID orderId, String processInstanceId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "訂單不存在: " + orderId
            ));

        order.setProcessInstanceId(processInstanceId);
        orderRepository.save(order);
    }

    public Order cancelOrderWithTimeout(UUID orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "訂單不存在: " + orderId
            ));

        order.cancelByTimeout();
        Order savedOrder = orderRepository.save(order);

        SagaEvent event = SagaEvent.create(
            orderId,
            SagaEventType.ORDER_CANCELLED_TIMEOUT,
            SALES_SERVICE
        );
        sagaEventRepository.save(event);

        return savedOrder;
    }
}
