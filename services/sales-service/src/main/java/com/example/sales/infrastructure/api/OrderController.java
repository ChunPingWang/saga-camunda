package com.example.sales.infrastructure.api;

import com.example.common.domain.Money;
import com.example.common.dto.ErrorResponse;
import com.example.sales.application.service.OrderService;
import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.model.Order;
import com.example.sales.infrastructure.api.dto.CreateOrderRequest;
import com.example.sales.infrastructure.api.dto.OrderResponse;
import com.example.sales.infrastructure.api.dto.SagaEventResponse;
import jakarta.validation.Valid;
import org.camunda.bpm.engine.RuntimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 訂單 REST 控制器.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private static final Logger log =
        LoggerFactory.getLogger(OrderController.class);

    private static final String IPHONE_17 = "IPHONE-17";
    private static final String IPHONE_17_NAME = "iPhone 17";
    private static final BigDecimal IPHONE_17_PRICE = new BigDecimal("35000");

    private final OrderService orderService;
    private final RuntimeService runtimeService;

    public OrderController(
            OrderService orderService,
            RuntimeService runtimeService
    ) {
        this.orderService = orderService;
        this.runtimeService = runtimeService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {
        log.info("Creating order for customer: {}", request.customerId());

        // MVP: 固定商品資訊
        String productName = IPHONE_17_NAME;
        Money amount = Money.twd(
            IPHONE_17_PRICE.multiply(BigDecimal.valueOf(request.quantity()))
        );

        Order order = orderService.createOrder(
            request.customerId(),
            request.productId(),
            productName,
            request.quantity(),
            amount
        );

        // 啟動 SAGA 流程
        Map<String, Object> variables = new HashMap<>();
        variables.put("orderId", order.getOrderId().toString());
        variables.put("customerId", request.customerId());
        variables.put("productId", request.productId());
        variables.put("productName", productName);
        variables.put("quantity", request.quantity());
        variables.put("amount", amount.amount());
        variables.put("currency", amount.currency());

        var processInstance = runtimeService.startProcessInstanceByKey(
            "order-saga",
            order.getOrderId().toString(),
            variables
        );

        orderService.setProcessInstanceId(
            order.getOrderId(),
            processInstance.getProcessInstanceId()
        );

        log.info(
            "Order created: {}, Process: {}",
            order.getOrderId(),
            processInstance.getProcessInstanceId()
        );

        return ResponseEntity
            .status(HttpStatus.ACCEPTED)
            .body(OrderResponse.from(order));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable UUID orderId) {
        return orderService.findOrder(orderId)
            .<ResponseEntity<?>>map(order -> ResponseEntity.ok(OrderResponse.from(order)))
            .orElseGet(() -> ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                    "ORDER_NOT_FOUND",
                    "訂單不存在: " + orderId
                )));
    }

    @GetMapping("/{orderId}/events")
    public ResponseEntity<?> getOrderEvents(@PathVariable UUID orderId) {
        if (!orderService.findOrder(orderId).isPresent()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                    "ORDER_NOT_FOUND",
                    "訂單不存在: " + orderId
                ));
        }

        List<SagaEventResponse> events = orderService.getOrderEvents(orderId)
            .stream()
            .map(SagaEventResponse::from)
            .toList();

        return ResponseEntity.ok(events);
    }
}
