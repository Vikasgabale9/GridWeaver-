package com.gridweaver.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.entity.TelemetryOutboxEvent;
import com.gridweaver.repository.TelemetryOutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TelemetryOutboxService {
    private final TelemetryOutboxRepository repository;
    private final ObjectMapper objectMapper;

    public TelemetryOutboxService(TelemetryOutboxRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /** Stores the event in the same database transaction as its telemetry measurement. */
    @Transactional
    public void enqueue(TelemetryEvent event) {
        try {
            TelemetryOutboxEvent outboxEvent = new TelemetryOutboxEvent();
            outboxEvent.setEventId(event.eventId().toString());
            outboxEvent.setNodeId(event.telemetry().nodeId());
            outboxEvent.setPayload(objectMapper.writeValueAsString(event));
            repository.save(outboxEvent);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize telemetry event for the outbox", exception);
        }
    }
}
