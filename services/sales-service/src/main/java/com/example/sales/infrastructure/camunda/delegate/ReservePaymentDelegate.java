package com.example.sales.infrastructure.camunda.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 預留支付委派.
 * 此委派用於 Service Task，External Task 由 Worker 處理。
 */
@Component("reservePaymentDelegate")
public class ReservePaymentDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(ReservePaymentDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String orderId = (String) execution.getVariable("orderId");
        log.info("Reserve payment request sent for order: {}", orderId);
    }
}
