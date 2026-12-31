package com.gridweaver.outbox;

import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridweaver.dto.GridNodeUpdateDTO;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.entity.TelemetryOutboxEvent;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.repository.TelemetryOutboxRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class TelemetryOutboxServiceTest {
    private TelemetryOutboxRepository repository;
    private TelemetryOutboxService service;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(TelemetryOutboxRepository.class);
        service = new TelemetryOutboxService(repository, new ObjectMapper().findAndRegisterModules());
    }

    @Test
    void storesSerializedEventInOutbox() {
        TelemetryEvent event = event();
        service.enqueue(event);

        ArgumentCaptor<TelemetryOutboxEvent> captor = ArgumentCaptor.forClass(TelemetryOutboxEvent.class);
        verify(repository).save(captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(event.eventId().toString(), captor.getValue().getEventId());
        org.junit.jupiter.api.Assertions.assertEquals(7L, captor.getValue().getNodeId());
        org.junit.jupiter.api.Assertions.assertTrue(captor.getValue().getPayload().contains(event.eventId().toString()));
    }

    private TelemetryEvent event() {
        TelemetryResponse response = new TelemetryResponse(1L, 7L, "NODE-007", "Test Node",
                230.0, 10.0, 0.95, 50.0, 35.0, 2185.0, TelemetryPhase.SINGLE_PHASE,
                TelemetrySeverity.NORMAL, List.of(), "TEST", Instant.now(), Instant.now());
        return new TelemetryEvent(UUID.randomUUID(), Instant.now(), response,
                new GridNodeUpdateDTO(7L, "ACTIVE", 2.185, 2.185, 0.0));
    }
}
