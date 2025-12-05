package com.example.sales.application.usecase;

import com.example.common.domain.Money;
import com.example.sales.domain.model.Order;

/**
 * 建立訂單使用案例介面.
 */
public interface CreateOrderUseCase {

    Order execute(
        String customerId,
        String productId,
        String productName,
        int quantity,
        Money amount
    );
}
