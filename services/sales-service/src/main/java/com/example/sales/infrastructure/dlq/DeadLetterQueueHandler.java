package com.example.sales.infrastructure.dlq;

import com.example.common.event.SagaEventType;
import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.port.SagaEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 死信佇列處理機制.
 * 當重試耗盡後，將失敗訊息送入死信佇列並發送告警。
 */
@Component
public class DeadLetterQueueHandler {

    private static final Logger log =
        LoggerFactory.getLogger(DeadLetterQueueHandler.class);

    private static final String DLQ_SERVICE = "dead-letter-queue";

    private final SagaEventRepository sagaEventRepository;

    public DeadLetterQueueHandler(SagaEventRepository sagaEventRepository) {
        this.sagaEventRepository = sagaEventRepository;
    }

    public void handleFailedMessage(
            UUID orderId,
            String operationType,
            String errorMessage,
            Throwable cause
    ) {
        log.error(
            "Message sent to DLQ - orderId: {}, operation: {}, error: {}",
            orderId, operationType, errorMessage, cause
        );

        // 記錄 DLQ 事件
        SagaEvent dlqEvent = SagaEvent.create(
            orderId,
            SagaEventType.SAGA_COMPENSATION_COMPLETED,
            DLQ_SERVICE
        );
        sagaEventRepository.save(dlqEvent);

        // 發送告警 (可整合 Slack、Email 等)
        sendAlert(orderId, operationType, errorMessage);
    }

    private void sendAlert(UUID orderId, String operationType, String errorMessage) {
        log.warn(
            "[ALERT] DLQ Message - Order: {}, Operation: {}, Error: {}",
            orderId, operationType, errorMessage
        );

        // TODO: 整合實際告警系統
        // - Slack Webhook
        // - Email 通知
        // - PagerDuty
    }

    public void processDeadLetterQueue() {
        log.info("Processing dead letter queue...");
        // TODO: 實作 DLQ 處理邏輯
        // - 重新處理
        // - 人工介入
        // - 自動補償
    }
}
