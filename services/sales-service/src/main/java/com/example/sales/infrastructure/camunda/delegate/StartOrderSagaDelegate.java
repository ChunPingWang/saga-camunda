package com.example.sales.infrastructure.camunda.delegate;

import com.example.common.event.SagaEventType;
import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.port.SagaEventRepository;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 啟動訂單 SAGA 委派.
 * 記錄 SAGA 開始事件。
 */
@Component("startOrderSagaDelegate")
public class StartOrderSagaDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(StartOrderSagaDelegate.class);
    private static final String SALES_SERVICE = "sales-service";

    private final SagaEventRepository sagaEventRepository;

    public StartOrderSagaDelegate(SagaEventRepository sagaEventRepository) {
        this.sagaEventRepository = sagaEventRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String orderIdStr = (String) execution.getVariable("orderId");
        UUID orderId = UUID.fromString(orderIdStr);

        log.info("Starting SAGA for order: {}", orderId);

        SagaEvent paymentRequestEvent = SagaEvent.create(
            orderId,
            SagaEventType.PAYMENT_RESERVE_REQUESTED,
            SALES_SERVICE
        );
        sagaEventRepository.save(paymentRequestEvent);

        SagaEvent inventoryRequestEvent = SagaEvent.create(
            orderId,
            SagaEventType.INVENTORY_RESERVE_REQUESTED,
            SALES_SERVICE
        );
        sagaEventRepository.save(inventoryRequestEvent);

        log.info("SAGA started for order: {}", orderId);
    }
}
