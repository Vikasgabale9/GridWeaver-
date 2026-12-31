package com.gridweaver.kafka;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.gridweaver.dto.GridNodeUpdateDTO;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.service.GridUpdateService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

class TelemetryKafkaConsumerTest {
    private SimpMessagingTemplate messagingTemplate;
    private GridUpdateService gridUpdateService;
    private TelemetryKafkaConsumer consumer;

    @BeforeEach
    void setUp() {
        messagingTemplate = org.mockito.Mockito.mock(SimpMessagingTemplate.class);
        gridUpdateService = org.mockito.Mockito.mock(GridUpdateService.class);
        consumer = new TelemetryKafkaConsumer(messagingTemplate, gridUpdateService);
    }

    @Test
    void broadcastsTelemetryAndGridUpdateAfterValidation() {
        TelemetryEvent event = event(7L);

        consumer.consumeTelemetry(event);

        verify(messagingTemplate).convertAndSend("/topic/telemetry", event.telemetry());
        verify(gridUpdateService).sendGridUpdate(event.gridUpdate());
    }

    @Test
    void rejectsEventsWhoseNodeIdsDoNotMatch() {
        TelemetryEvent event = event(7L);
        event = new TelemetryEvent(event.eventId(), event.occurredAt(), event.telemetry(),
                new GridNodeUpdateDTO(8L, "ACTIVE", 2.185, 2.185, 0.0));

        TelemetryEvent invalid = event;
        assertThrows(IllegalArgumentException.class, () -> consumer.consumeTelemetry(invalid));
        verify(messagingTemplate, never()).convertAndSend(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any());
        verify(gridUpdateService, never()).sendGridUpdate(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsMissingRequiredEventFields() {
        assertThrows(IllegalArgumentException.class,
                () -> consumer.consumeTelemetry(new TelemetryEvent(UUID.randomUUID(), Instant.now(), null, null)));
    }

    private TelemetryEvent event(Long nodeId) {
        TelemetryResponse response = new TelemetryResponse(1L, nodeId, "NODE-007", "Test Node",
                230.0, 10.0, 0.95, 50.0, 35.0, 2185.0, TelemetryPhase.SINGLE_PHASE,
                TelemetrySeverity.NORMAL, List.of(), "TEST", Instant.now(), Instant.now());
        return new TelemetryEvent(UUID.randomUUID(), Instant.now(), response,
                new GridNodeUpdateDTO(nodeId, "ACTIVE", 2.185, 2.185, 0.0));
    }
}
