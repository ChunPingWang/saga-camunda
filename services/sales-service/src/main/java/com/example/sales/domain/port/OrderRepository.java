package com.example.sales.domain.port;

import com.example.sales.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

/**
 * 訂單儲存庫埠介面.
 * 定義領域層對訂單持久化的需求。
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID orderId);

    boolean existsById(UUID orderId);
}
