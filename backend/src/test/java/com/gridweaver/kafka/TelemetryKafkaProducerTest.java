package com.gridweaver.kafka;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridweaver.dto.GridNodeUpdateDTO;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.exception.TelemetryEventPublishingException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class TelemetryKafkaProducerTest {
    private KafkaTemplate<String, TelemetryEvent> kafkaTemplate;
    private TelemetryKafkaProducer producer;

    @BeforeEach
    void setUp() {
        kafkaTemplate = org.mockito.Mockito.mock(KafkaTemplate.class);
        producer = new TelemetryKafkaProducer(kafkaTemplate, "gridweaver-telemetry-events", 1000);
    }

    @Test
    void publishesEventUsingNodeIdAsKafkaKey() {
        TelemetryEvent event = event();
        when(kafkaTemplate.send(eq("gridweaver-telemetry-events"), eq("7"), eq(event)))
                .thenReturn(CompletableFuture.completedFuture(null));

        producer.publish(event);

        verify(kafkaTemplate).send("gridweaver-telemetry-events", "7", event);
    }

    @Test
    void throwsWhenBrokerDoesNotAcknowledgeEvent() {
        TelemetryEvent event = event();
        CompletableFuture<SendResult<String, TelemetryEvent>> failed = new CompletableFuture<>();
        failed.completeExceptionally(new IllegalStateException("broker unavailable"));
        when(kafkaTemplate.send(eq("gridweaver-telemetry-events"), eq("7"), eq(event))).thenReturn(failed);

        assertThrows(TelemetryEventPublishingException.class, () -> producer.publish(event));
    }

    private TelemetryEvent event() {
        TelemetryResponse response = new TelemetryResponse(1L, 7L, "NODE-007", "Test Node",
                230.0, 10.0, 0.95, 50.0, 35.0, 2185.0, TelemetryPhase.SINGLE_PHASE,
                TelemetrySeverity.NORMAL, List.of(), "TEST", Instant.now(), Instant.now());
        return new TelemetryEvent(UUID.randomUUID(), Instant.now(), response,
                new GridNodeUpdateDTO(7L, "ACTIVE", 2.185, 2.185, 0.0));
    }
}
