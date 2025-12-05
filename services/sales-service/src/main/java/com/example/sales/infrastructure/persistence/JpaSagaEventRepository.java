package com.example.sales.infrastructure.persistence;

import com.example.sales.domain.event.SagaEvent;
import com.example.sales.domain.port.SagaEventRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * SAGA 事件 JPA 儲存庫實作.
 */
@Repository
public class JpaSagaEventRepository implements SagaEventRepository {

    private final SpringDataSagaEventRepository springDataRepository;

    public JpaSagaEventRepository(
            SpringDataSagaEventRepository springDataRepository
    ) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public SagaEvent save(SagaEvent event) {
        SagaEventJpaEntity entity = toEntity(event);
        SagaEventJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<SagaEvent> findByOrderId(UUID orderId) {
        return springDataRepository.findByOrderIdOrderByTimestampAsc(orderId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private SagaEventJpaEntity toEntity(SagaEvent event) {
        SagaEventJpaEntity entity = new SagaEventJpaEntity();
        entity.setEventId(event.getEventId());
        entity.setOrderId(event.getOrderId());
        entity.setEventType(event.getEventType());
        entity.setSourceService(event.getSourceService());
        entity.setPayload(event.getPayload());
        entity.setTimestamp(event.getTimestamp());
        return entity;
    }

    private SagaEvent toDomain(SagaEventJpaEntity entity) {
        return new SagaEvent.Builder()
                .eventId(entity.getEventId())
                .orderId(entity.getOrderId())
                .eventType(entity.getEventType())
                .sourceService(entity.getSourceService())
                .payload(entity.getPayload())
                .timestamp(entity.getTimestamp())
                .build();
    }
}

interface SpringDataSagaEventRepository
        extends JpaRepository<SagaEventJpaEntity, UUID> {
    List<SagaEventJpaEntity> findByOrderIdOrderByTimestampAsc(UUID orderId);
}
