package com.example.sales.infrastructure.camunda.delegate;

import com.example.sales.application.service.OrderService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 確認訂單委派.
 * 在支付與庫存皆成功後，確認訂單。
 */
@Component("confirmOrderDelegate")
public class ConfirmOrderDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(ConfirmOrderDelegate.class);

    private final OrderService orderService;

    public ConfirmOrderDelegate(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String orderIdStr = (String) execution.getVariable("orderId");
        UUID orderId = UUID.fromString(orderIdStr);

        log.info("Confirming order: {}", orderId);

        orderService.confirmOrder(orderId);

        log.info("Order confirmed: {}", orderId);
    }
}
