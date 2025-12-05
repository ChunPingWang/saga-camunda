package com.example.sales.domain.port;

import com.example.sales.domain.event.SagaEvent;

import java.util.List;
import java.util.UUID;

/**
 * SAGA 事件儲存庫埠介面.
 * 定義領域層對 SAGA 事件持久化的需求。
 */
public interface SagaEventRepository {

    SagaEvent save(SagaEvent event);

    List<SagaEvent> findByOrderId(UUID orderId);
}
