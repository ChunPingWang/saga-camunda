package com.example.sales.infrastructure.camunda.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 補償庫存委派.
 * 在補償流程中記錄庫存釋放事件。
 * 實際釋放操作由 External Task Worker 執行。
 */
@Component("compensateInventoryDelegate")
public class CompensateInventoryDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(CompensateInventoryDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String orderIdStr = (String) execution.getVariable("orderId");
        UUID orderId = UUID.fromString(orderIdStr);

        log.info("Initiating inventory compensation for order: {}", orderId);

        execution.setVariable("inventoryCompensationInitiated", true);

        log.info("Inventory compensation initiated for order: {}", orderId);
    }
}
