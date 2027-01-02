
/**
 * Telemetry Service Implementation for the GridWeaver application.
 *
 * This class is responsible for managing telemetry-related business
 * operations and coordinating communication between different
 * application components.
 *
 * The service handles incoming telemetry requests, validates input
 * parameters, processes event information, and coordinates persistence
 * operations through the appropriate repository interfaces.
 *
 * It provides a centralized location for telemetry processing logic
 * while maintaining separation of concerns between controllers,
 * services, repositories, and external messaging infrastructure.
 *
 * The implementation is designed to support reliable event processing,
 * consistent application behaviour, maintainable business logic,
 * and predictable error handling.
 *
 * Additional responsibilities include handling invalid input,
 * managing unexpected processing failures, maintaining useful
 * application logs, and supporting integration with asynchronous
 * event-driven communication systems.
 *
 * Transaction management should ensure that related database
 * operations remain consistent and that partial failures do not
 * leave application data in an unexpected state.
 *
 * Telemetry events should be processed carefully to avoid duplicate
 * operations and unnecessary database interactions.
 *
 * The service should remain compatible with the existing GridWeaver
 * architecture and follow established project coding conventions.
 *
 * Future enhancements may include improved monitoring, performance
 * optimization, event tracing, enhanced validation, and expanded
 * automated testing.
 *
 * All methods should prioritize readability, maintainability,
 * reliability, security, and efficient resource utilization.
 */




package com.gridweaver.service;

import com.gridweaver.dto.GridNodeUpdateDTO;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.TelemetryIngestRequest;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.entity.GridNode;
import com.gridweaver.entity.TelemetryMeasurement;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import com.gridweaver.exception.ResourceNotFoundException;
import com.gridweaver.repository.GridNodeRepository;
import com.gridweaver.repository.TelemetryMeasurementRepository;
import java.time.Instant;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.gridweaver.outbox.TelemetryOutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TelemetryServiceImpl implements TelemetryService {
    private static final double THREE_PHASE_FACTOR = Math.sqrt(3.0);
    private final GridNodeRepository nodeRepository;
    private final TelemetryMeasurementRepository telemetryRepository;
    private final TelemetryOutboxService telemetryOutboxService;
    private final double warningTemperatureC;
    private final double criticalTemperatureC;
    private final double nominalFrequencyHz;
    private final double frequencyToleranceHz;

    public TelemetryServiceImpl(GridNodeRepository nodeRepository,
            TelemetryMeasurementRepository telemetryRepository,
            TelemetryOutboxService telemetryOutboxService,
            @Value("${gridweaver.telemetry.warning-temperature-c:70}") double warningTemperatureC,
            @Value("${gridweaver.telemetry.critical-temperature-c:90}") double criticalTemperatureC,
            @Value("${gridweaver.telemetry.nominal-frequency-hz:50}") double nominalFrequencyHz,
            @Value("${gridweaver.telemetry.frequency-tolerance-hz:1}") double frequencyToleranceHz) {
        this.nodeRepository = nodeRepository;
        this.telemetryRepository = telemetryRepository;
        this.telemetryOutboxService = telemetryOutboxService;
        this.warningTemperatureC = warningTemperatureC;
        this.criticalTemperatureC = criticalTemperatureC;
        this.nominalFrequencyHz = nominalFrequencyHz;
        this.frequencyToleranceHz = frequencyToleranceHz;
    }

    @Override
    public TelemetryResponse ingest(Long nodeId, TelemetryIngestRequest request) {
        GridNode node = findNode(nodeId);
        if (node.getStatus() == GridNodeStatus.OFFLINE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Telemetry cannot be accepted for an OFFLINE grid node");
        }
        Instant measuredAt = request.getMeasuredAt() == null ? Instant.now() : request.getMeasuredAt();
        if (measuredAt.isAfter(Instant.now().plusSeconds(300))) {
            throw new IllegalArgumentException("measuredAt cannot be more than five minutes in the future");
        }

        double activePowerW = calculateActivePower(request.getVoltage(), request.getCurrent(),
                request.getPowerFactor(), request.getPhaseType());
        List<String> anomalies = detectAnomalies(node, request, activePowerW);
        TelemetrySeverity severity = classifySeverity(anomalies, request.getTemperature(), node, activePowerW);

        TelemetryMeasurement measurement = new TelemetryMeasurement();
        measurement.setNode(node);
        measurement.setVoltage(request.getVoltage());
        measurement.setCurrent(request.getCurrent());
        measurement.setPowerFactor(request.getPowerFactor());
        measurement.setFrequency(request.getFrequency());
        measurement.setTemperature(request.getTemperature());
        measurement.setActivePowerW(activePowerW);
        measurement.setPhaseType(request.getPhaseType());
        measurement.setSeverity(severity);
        measurement.setAnomalies(anomalies);
        measurement.setSource(request.getSource() == null || request.getSource().isBlank()
                ? "API" : request.getSource().trim().toUpperCase());
        measurement.setMeasuredAt(measuredAt);
        measurement.setReceivedAt(Instant.now());
        TelemetryMeasurement saved = telemetryRepository.save(measurement);

        if (severity != TelemetrySeverity.NORMAL && node.getStatus() != GridNodeStatus.OFFLINE) {
            node.setStatus(GridNodeStatus.WARNING);
            nodeRepository.save(node);
        }

        TelemetryResponse response = toResponse(saved);
        GridNodeUpdateDTO gridUpdate = new GridNodeUpdateDTO(
                node.getId(), node.getStatus().name(), activePowerW / 1000.0,
                activePowerW / 1000.0, 0.0);
        TelemetryEvent event = new TelemetryEvent(UUID.randomUUID(), Instant.now(), response, gridUpdate);
        telemetryOutboxService.enqueue(event);
        return response;
    }

    @Override
    public TelemetryResponse simulate(Long nodeId) {
        GridNode node = findNode(nodeId);
        TelemetryIngestRequest request = new TelemetryIngestRequest();
        TelemetryPhase phase = TelemetryPhase.SINGLE_PHASE;
        double nominalVoltage = 230.0;
        if (node.getRatedCapacityKw() != null && node.getRatedCapacityKw() >= 100.0) {
            phase = TelemetryPhase.THREE_PHASE;
            nominalVoltage = 400.0;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        request.setVoltage(round(nominalVoltage * random.nextDouble(0.97, 1.04)));
        request.setCurrent(round(random.nextDouble(5.0, 45.0)));
        request.setPowerFactor(round(random.nextDouble(0.88, 0.99)));
        request.setFrequency(round(random.nextDouble(49.7, 50.3)));
        request.setTemperature(round(random.nextDouble(28.0, 66.0)));
        request.setPhaseType(phase);
        request.setMeasuredAt(Instant.now());
        request.setSource("SIMULATOR");
        return ingest(nodeId, request);
    }

    @Override
    @Transactional(readOnly = true)
    public TelemetryResponse getLatest(Long nodeId) {
        findNode(nodeId);
        return telemetryRepository.findFirstByNode_IdOrderByMeasuredAtDesc(nodeId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No telemetry found for grid node ID: " + nodeId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TelemetryResponse> getHistory(Long nodeId, Pageable pageable) {
        findNode(nodeId);
        return telemetryRepository.findByNode_IdOrderByMeasuredAtDesc(nodeId, pageable).map(this::toResponse);
    }

    public double calculateActivePower(Double voltage, Double current, Double powerFactor, TelemetryPhase phase) {
        double phaseFactor = phase == TelemetryPhase.THREE_PHASE ? THREE_PHASE_FACTOR : 1.0;
        return round(phaseFactor * voltage * current * powerFactor);
    }

    private List<String> detectAnomalies(GridNode node, TelemetryIngestRequest request, double activePowerW) {
        List<String> anomalies = new ArrayList<>();
        double nominalVoltage = request.getPhaseType() == TelemetryPhase.THREE_PHASE ? 400.0 : 230.0;
        double voltageDeviation = Math.abs(request.getVoltage() - nominalVoltage) / nominalVoltage;
        if (voltageDeviation > 0.10) anomalies.add("Voltage is outside the nominal range by more than 10%");
        if (Math.abs(request.getFrequency() - nominalFrequencyHz) > frequencyToleranceHz) {
            anomalies.add("Grid frequency is outside the configured operating range");
        }
        if (request.getTemperature() >= warningTemperatureC) {
            anomalies.add("Equipment temperature is above the warning threshold");
        }
        if (request.getPowerFactor() < 0.85) anomalies.add("Power factor is below 0.85");
        if (node.getRatedCapacityKw() != null && activePowerW / 1000.0 > node.getRatedCapacityKw()) {
            anomalies.add("Measured active power exceeds the node rated capacity");
        }
        return anomalies;
    }

    private TelemetrySeverity classifySeverity(List<String> anomalies, double temperature,
            GridNode node, double activePowerW) {
        if (temperature >= criticalTemperatureC) return TelemetrySeverity.CRITICAL;
        if (node.getRatedCapacityKw() != null
                && activePowerW / 1000.0 > node.getRatedCapacityKw() * 1.10) {
            return TelemetrySeverity.CRITICAL;
        }
        return anomalies.isEmpty() ? TelemetrySeverity.NORMAL : TelemetrySeverity.WARNING;
    }

    private GridNode findNode(Long nodeId) {
        return nodeRepository.findById(nodeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grid node not found with ID: " + nodeId));
    }

    private TelemetryResponse toResponse(TelemetryMeasurement measurement) {
        GridNode node = measurement.getNode();
        return new TelemetryResponse(measurement.getId(), node.getId(), node.getCode(), node.getName(),
                measurement.getVoltage(), measurement.getCurrent(), measurement.getPowerFactor(),
                measurement.getFrequency(), measurement.getTemperature(), measurement.getActivePowerW(),
                measurement.getPhaseType(), measurement.getSeverity(), measurement.getAnomalies(),
                measurement.getSource(), measurement.getMeasuredAt(), measurement.getReceivedAt());
    }

    private double round(double value) { return Math.round(value * 100.0) / 100.0; }
}
