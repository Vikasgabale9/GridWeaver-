package com.gridweaver.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridweaver.dto.GridNodeUpdateDTO;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.entity.TelemetryOutboxEvent;
import com.gridweaver.enums.OutboxEventStatus;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.exception.TelemetryEventPublishingException;
import com.gridweaver.kafka.TelemetryKafkaProducer;
import com.gridweaver.repository.TelemetryOutboxRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

class TelemetryOutboxPublisherTest {
    private TelemetryOutboxRepository repository;
    private TelemetryKafkaProducer producer;
    private ObjectMapper objectMapper;
    private TelemetryOutboxPublisher publisher;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(TelemetryOutboxRepository.class);
        producer = org.mockito.Mockito.mock(TelemetryKafkaProducer.class);
        objectMapper = new ObjectMapper().findAndRegisterModules();
        publisher = new TelemetryOutboxPublisher(repository, producer, objectMapper, 10, 3, 1000);
    }

    @Test
    void marksEventPublishedAfterKafkaAcknowledgement() throws Exception {
        TelemetryEvent event = event();
        TelemetryOutboxEvent outboxEvent = outbox(event);
        when(repository.findReadyForPublishing(any(), any(), any(Pageable.class))).thenReturn(List.of(outboxEvent));

        publisher.publishPendingEvents();

        assertEquals(OutboxEventStatus.PUBLISHED, outboxEvent.getStatus());
        org.junit.jupiter.api.Assertions.assertNotNull(outboxEvent.getPublishedAt());
        verify(producer).publish(event);
    }

    @Test
    void schedulesRetryWhenKafkaPublishingFails() throws Exception {
        TelemetryEvent event = event();
        TelemetryOutboxEvent outboxEvent = outbox(event);
        when(repository.findReadyForPublishing(any(), any(), any(Pageable.class))).thenReturn(List.of(outboxEvent));
        doThrow(new TelemetryEventPublishingException("broker unavailable", new IllegalStateException()))
                .when(producer).publish(any(TelemetryEvent.class));

        publisher.publishPendingEvents();

        assertEquals(OutboxEventStatus.PENDING, outboxEvent.getStatus());
        assertEquals(1, outboxEvent.getAttempts());
        org.junit.jupiter.api.Assertions.assertTrue(outboxEvent.getNextAttemptAt().isAfter(Instant.now()));
    }

    private TelemetryOutboxEvent outbox(TelemetryEvent event) throws Exception {
        TelemetryOutboxEvent outboxEvent = new TelemetryOutboxEvent();
        outboxEvent.setEventId(event.eventId().toString());
        outboxEvent.setNodeId(event.telemetry().nodeId());
        outboxEvent.setPayload(objectMapper.writeValueAsString(event));
        outboxEvent.setStatus(OutboxEventStatus.PENDING);
        outboxEvent.setNextAttemptAt(Instant.now().minusSeconds(1));
        return outboxEvent;
    }

    private TelemetryEvent event() {
        TelemetryResponse response = new TelemetryResponse(1L, 7L, "NODE-007", "Test Node",
                230.0, 10.0, 0.95, 50.0, 35.0, 2185.0, TelemetryPhase.SINGLE_PHASE,
                TelemetrySeverity.NORMAL, List.of(), "TEST", Instant.now(), Instant.now());
        return new TelemetryEvent(UUID.randomUUID(), Instant.now(), response,
                new GridNodeUpdateDTO(7L, "ACTIVE", 2.185, 2.185, 0.0));
    }
}
