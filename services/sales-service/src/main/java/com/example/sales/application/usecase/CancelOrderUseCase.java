package com.example.sales.application.usecase;

import com.example.sales.domain.model.Order;
import com.example.sales.domain.port.OrderRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 取消訂單使用案例.
 */
@Component
public class CancelOrderUseCase {

    private final OrderRepository orderRepository;

    public CancelOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order execute(UUID orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                "訂單不存在: " + orderId
            ));

        order.cancel();
        return orderRepository.save(order);
    }
}
