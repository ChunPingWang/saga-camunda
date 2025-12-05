package com.example.payment.infrastructure.camunda;

import com.example.common.domain.Money;
import com.example.payment.application.service.PaymentReservationService;
import com.example.payment.domain.model.PaymentReservation;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * 支付 External Task Worker.
 * 處理來自 Camunda 的支付相關外部任務。
 */
@Component
public class PaymentExternalTaskWorker {

    private static final Logger log =
        LoggerFactory.getLogger(PaymentExternalTaskWorker.class);

    private static final String TOPIC_RESERVE_PAYMENT = "reserve-payment";
    private static final String TOPIC_RELEASE_PAYMENT = "release-payment";

    private final PaymentReservationService paymentService;
    private final String camundaEngineUrl;
    private ExternalTaskClient client;

    public PaymentExternalTaskWorker(
            PaymentReservationService paymentService,
            @Value("${camunda.engine.url}") String camundaEngineUrl
    ) {
        this.paymentService = paymentService;
        this.camundaEngineUrl = camundaEngineUrl;
    }

    @PostConstruct
    public void start() {
        log.info(
            "Starting Payment External Task Worker, connecting to: {}",
            camundaEngineUrl
        );

        client = ExternalTaskClient.create()
            .baseUrl(camundaEngineUrl)
            .asyncResponseTimeout(10000)
            .build();

        client.subscribe(TOPIC_RESERVE_PAYMENT)
            .lockDuration(30000)
            .handler(new ReservePaymentHandler())
            .open();

        client.subscribe(TOPIC_RELEASE_PAYMENT)
            .lockDuration(30000)
            .handler(new ReleasePaymentHandler())
            .open();

        log.info("Payment External Task Worker started");
    }

    @PreDestroy
    public void stop() {
        if (client != null) {
            client.stop();
            log.info("Payment External Task Worker stopped");
        }
    }

    private class ReservePaymentHandler implements ExternalTaskHandler {

        @Override
        public void execute(
                ExternalTask task,
                ExternalTaskService service
        ) {
            String orderIdStr = task.getVariable("orderId");
            String customerId = task.getVariable("customerId");
            BigDecimal amount = task.getVariable("amount");
            String currency = task.getVariable("currency");

            log.info(
                "Processing reserve-payment for order: {}, amount: {} {}",
                orderIdStr, amount, currency
            );

            try {
                UUID orderId = UUID.fromString(orderIdStr);
                Money money = new Money(amount, currency);

                PaymentReservation reservation = paymentService.reserve(
                    orderId, customerId, money
                );

                log.info(
                    "Payment reserved successfully: {}",
                    reservation.getReservationId()
                );

                service.complete(task);

            } catch (Exception e) {
                log.error(
                    "Failed to reserve payment for order: {}",
                    orderIdStr, e
                );
                service.handleBpmnError(
                    task,
                    "PAYMENT_FAILED",
                    e.getMessage()
                );
            }
        }
    }

    private class ReleasePaymentHandler implements ExternalTaskHandler {

        @Override
        public void execute(
                ExternalTask task,
                ExternalTaskService service
        ) {
            String orderIdStr = task.getVariable("orderId");

            log.info(
                "Processing release-payment (compensation) for order: {}",
                orderIdStr
            );

            try {
                UUID orderId = UUID.fromString(orderIdStr);

                paymentService.release(orderId);

                log.info(
                    "Payment released successfully for order: {}",
                    orderId
                );

                service.complete(task);

            } catch (Exception e) {
                log.error(
                    "Failed to release payment for order: {}",
                    orderIdStr, e
                );
                service.handleFailure(
                    task,
                    e.getMessage(),
                    e.toString(),
                    3,
                    5000L
                );
            }
        }
    }
}
