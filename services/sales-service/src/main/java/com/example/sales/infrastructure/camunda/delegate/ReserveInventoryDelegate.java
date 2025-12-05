package com.example.sales.infrastructure.camunda.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 預留庫存委派.
 * 此委派用於 Service Task，External Task 由 Worker 處理。
 */
@Component("reserveInventoryDelegate")
public class ReserveInventoryDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(ReserveInventoryDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String orderId = (String) execution.getVariable("orderId");
        log.info("Reserve inventory request sent for order: {}", orderId);
    }
}
