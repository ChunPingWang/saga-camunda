package com.example.sales.infrastructure.camunda.delegate;

import com.example.sales.application.service.OrderService;
import com.example.sales.domain.model.Order;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 逾時取消訂單委派.
 * 在逾時補償流程中取消訂單並標記為逾時狀態。
 */
@Component("timeoutCancelDelegate")
public class TimeoutCancelDelegate implements JavaDelegate {

    private static final Logger log =
        LoggerFactory.getLogger(TimeoutCancelDelegate.class);

    private final OrderService orderService;

    public TimeoutCancelDelegate(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String orderIdStr = (String) execution.getVariable("orderId");
        UUID orderId = UUID.fromString(orderIdStr);

        log.warn("Cancelling order due to timeout: {}", orderId);

        Order order = orderService.cancelOrderWithTimeout(orderId);

        log.info("Order cancelled due to timeout: {}, status: {}",
            orderId, order.getStatus());
    }
}
