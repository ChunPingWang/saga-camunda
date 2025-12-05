package com.example.sales.infrastructure.camunda.delegate;

import com.example.sales.application.service.OrderService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 取消訂單委派.
 * 在補償流程中取消訂單。
 */
@Component("cancelOrderDelegate")
public class CancelOrderDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(CancelOrderDelegate.class);

    private final OrderService orderService;

    public CancelOrderDelegate(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String orderIdStr = (String) execution.getVariable("orderId");
        UUID orderId = UUID.fromString(orderIdStr);

        log.info("Cancelling order due to compensation: {}", orderId);

        orderService.cancelOrder(orderId);

        log.info("Order cancelled: {}", orderId);
    }
}
