package com.gridweaver.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridweaver.dto.TelemetryIngestRequest;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.entity.GridNode;
import com.gridweaver.entity.TelemetryMeasurement;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.repository.GridNodeRepository;
import com.gridweaver.repository.TelemetryMeasurementRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class TelemetryServiceImplTest {
    private GridNodeRepository nodeRepository;
    private TelemetryMeasurementRepository telemetryRepository;
    private SimpMessagingTemplate messagingTemplate;
    private TelemetryServiceImpl service;
    private GridNode node;

    @BeforeEach
    void setUp() {
        nodeRepository = Mockito.mock(GridNodeRepository.class);
        telemetryRepository = Mockito.mock(TelemetryMeasurementRepository.class);
        messagingTemplate = Mockito.mock(SimpMessagingTemplate.class);
        service = new TelemetryServiceImpl(nodeRepository, telemetryRepository, messagingTemplate, 70, 90, 50, 1);
        node = new GridNode();
        node.setId(7L);
        node.setCode("NODE-007");
        node.setName("Test Node");
        node.setStatus(GridNodeStatus.ACTIVE);
        node.setRatedCapacityKw(100.0);
        when(nodeRepository.findById(7L)).thenReturn(Optional.of(node));
        when(telemetryRepository.save(any(TelemetryMeasurement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void calculatesSinglePhaseActivePower() {
        assertEquals(2300.0, service.calculateActivePower(230.0, 10.0, 1.0, TelemetryPhase.SINGLE_PHASE), 0.001);
    }

    @Test
    void calculatesThreePhaseActivePower() {
        assertEquals(6928.2, service.calculateActivePower(400.0, 10.0, 1.0, TelemetryPhase.THREE_PHASE), 0.001);
    }

    @Test
    void persistsNormalReadingAndPublishesUpdates() {
        TelemetryIngestRequest request = request(230, 10, 0.95, 50, 35, TelemetryPhase.SINGLE_PHASE);
        TelemetryResponse response = service.ingest(7L, request);

        assertEquals(2185.0, response.activePowerW(), 0.001);
        assertEquals(TelemetrySeverity.NORMAL, response.severity());
        assertEquals("API", response.source());
        verify(telemetryRepository).save(any(TelemetryMeasurement.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/telemetry"), any(TelemetryResponse.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/grid"), any(Object.class));
    }

    @Test
    void flagsHighTemperatureAsCriticalAndMarksNodeWarning() {
        TelemetryIngestRequest request = request(230, 10, 0.95, 50, 95, TelemetryPhase.SINGLE_PHASE);
        TelemetryResponse response = service.ingest(7L, request);

        assertEquals(TelemetrySeverity.CRITICAL, response.severity());
        assertEquals(GridNodeStatus.WARNING, node.getStatus());
        assertEquals(1, response.anomalies().size());
        verify(nodeRepository).save(node);
    }

    @Test
    void rejectsTelemetryForOfflineNode() {
        node.setStatus(GridNodeStatus.OFFLINE);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.ingest(7L, request(230, 10, 0.95, 50, 35, TelemetryPhase.SINGLE_PHASE)));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void rejectsMeasurementTimestampTooFarInFuture() {
        TelemetryIngestRequest request = request(230, 10, 0.95, 50, 35, TelemetryPhase.SINGLE_PHASE);
        request.setMeasuredAt(java.time.Instant.now().plusSeconds(600));
        assertThrows(IllegalArgumentException.class, () -> service.ingest(7L, request));
    }

    private TelemetryIngestRequest request(double voltage, double current, double powerFactor,
            double frequency, double temperature, TelemetryPhase phase) {
        TelemetryIngestRequest request = new TelemetryIngestRequest();
        request.setVoltage(voltage);
        request.setCurrent(current);
        request.setPowerFactor(powerFactor);
        request.setFrequency(frequency);
        request.setTemperature(temperature);
        request.setPhaseType(phase);
        return request;
    }
}
