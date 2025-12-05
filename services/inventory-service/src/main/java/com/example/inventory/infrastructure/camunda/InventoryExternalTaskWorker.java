package com.example.inventory.infrastructure.camunda;

import com.example.inventory.application.service.InventoryReservationService;
import com.example.inventory.domain.model.InventoryReservation;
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

import java.util.UUID;

/**
 * 庫存 External Task Worker.
 * 處理來自 Camunda 的庫存相關外部任務。
 */
@Component
public class InventoryExternalTaskWorker {

    private static final Logger log =
        LoggerFactory.getLogger(InventoryExternalTaskWorker.class);

    private static final String TOPIC_RESERVE_INVENTORY = "reserve-inventory";
    private static final String TOPIC_RELEASE_INVENTORY = "release-inventory";

    private final InventoryReservationService inventoryService;
    private final String camundaEngineUrl;
    private ExternalTaskClient client;

    public InventoryExternalTaskWorker(
            InventoryReservationService inventoryService,
            @Value("${camunda.engine.url}") String camundaEngineUrl
    ) {
        this.inventoryService = inventoryService;
        this.camundaEngineUrl = camundaEngineUrl;
    }

    @PostConstruct
    public void start() {
        log.info(
            "Starting Inventory External Task Worker, connecting to: {}",
            camundaEngineUrl
        );

        client = ExternalTaskClient.create()
            .baseUrl(camundaEngineUrl)
            .asyncResponseTimeout(10000)
            .build();

        client.subscribe(TOPIC_RESERVE_INVENTORY)
            .lockDuration(30000)
            .handler(new ReserveInventoryHandler())
            .open();

        client.subscribe(TOPIC_RELEASE_INVENTORY)
            .lockDuration(30000)
            .handler(new ReleaseInventoryHandler())
            .open();

        log.info("Inventory External Task Worker started");
    }

    @PreDestroy
    public void stop() {
        if (client != null) {
            client.stop();
            log.info("Inventory External Task Worker stopped");
        }
    }

    private class ReserveInventoryHandler implements ExternalTaskHandler {

        @Override
        public void execute(
                ExternalTask task,
                ExternalTaskService service
        ) {
            String orderIdStr = task.getVariable("orderId");
            String productId = task.getVariable("productId");
            Integer quantity = task.getVariable("quantity");

            log.info(
                "Processing reserve-inventory for order: {}, product: {}",
                orderIdStr, productId
            );

            try {
                UUID orderId = UUID.fromString(orderIdStr);

                InventoryReservation reservation = inventoryService.reserve(
                    orderId, productId, quantity
                );

                log.info(
                    "Inventory reserved successfully: {}",
                    reservation.getReservationId()
                );

                service.complete(task);

            } catch (Exception e) {
                log.error(
                    "Failed to reserve inventory for order: {}",
                    orderIdStr, e
                );
                service.handleBpmnError(
                    task,
                    "INVENTORY_FAILED",
                    e.getMessage()
                );
            }
        }
    }

    private class ReleaseInventoryHandler implements ExternalTaskHandler {

        @Override
        public void execute(
                ExternalTask task,
                ExternalTaskService service
        ) {
            String orderIdStr = task.getVariable("orderId");

            log.info(
                "Processing release-inventory (compensation) for order: {}",
                orderIdStr
            );

            try {
                UUID orderId = UUID.fromString(orderIdStr);

                inventoryService.release(orderId);

                log.info(
                    "Inventory released successfully for order: {}",
                    orderId
                );

                service.complete(task);

            } catch (Exception e) {
                log.error(
                    "Failed to release inventory for order: {}",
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
