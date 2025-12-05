package com.example.sales.infrastructure.persistence;

import com.example.common.domain.Money;
import com.example.sales.domain.model.Order;
import com.example.sales.domain.port.OrderRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 訂單 JPA 儲存庫實作.
 */
@Repository
public class JpaOrderRepository implements OrderRepository {

    private final SpringDataOrderRepository springDataRepository;

    public JpaOrderRepository(SpringDataOrderRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = toEntity(order);
        OrderJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return springDataRepository.findById(orderId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID orderId) {
        return springDataRepository.existsById(orderId);
    }

    private OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setOrderId(order.getOrderId());
        entity.setCustomerId(order.getCustomerId());
        entity.setProductId(order.getProductId());
        entity.setProductName(order.getProductName());
        entity.setQuantity(order.getQuantity());
        entity.setAmount(order.getAmount().amount());
        entity.setCurrency(order.getAmount().currency());
        entity.setStatus(order.getStatus());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setProcessInstanceId(order.getProcessInstanceId());
        return entity;
    }

    private Order toDomain(OrderJpaEntity entity) {
        return new Order.Builder()
                .orderId(entity.getOrderId())
                .customerId(entity.getCustomerId())
                .productId(entity.getProductId())
                .productName(entity.getProductName())
                .quantity(entity.getQuantity())
                .amount(new Money(entity.getAmount(), entity.getCurrency()))
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .processInstanceId(entity.getProcessInstanceId())
                .build();
    }
}

interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, UUID> {
}
