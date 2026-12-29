package com.gridweaver.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.gridweaver.entity.GridNode;
import com.gridweaver.entity.TelemetryMeasurement;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class TelemetryMeasurementRepositoryTest {
    @Autowired private GridNodeRepository nodeRepository;
    @Autowired private TelemetryMeasurementRepository telemetryRepository;

    @Test
    void persistsMeasurementAndAnomalyDetailsForGridNode() {
        GridNode node = new GridNode();
        node.setCode("TEST-NODE-1");
        node.setName("Repository Test Node");
        node.setLatitude(17.385);
        node.setLongitude(78.4867);
        node.setStatus(GridNodeStatus.ACTIVE);
        node = nodeRepository.saveAndFlush(node);

        TelemetryMeasurement measurement = new TelemetryMeasurement();
        measurement.setNode(node);
        measurement.setVoltage(230.0);
        measurement.setCurrent(12.0);
        measurement.setPowerFactor(0.95);
        measurement.setFrequency(50.0);
        measurement.setTemperature(76.0);
        measurement.setActivePowerW(2622.0);
        measurement.setPhaseType(TelemetryPhase.SINGLE_PHASE);
        measurement.setSeverity(TelemetrySeverity.WARNING);
        measurement.setSource("TEST");
        measurement.setMeasuredAt(Instant.now());
        measurement.setReceivedAt(Instant.now());
        measurement.setAnomalies(List.of("Equipment temperature is above the warning threshold"));
        telemetryRepository.saveAndFlush(measurement);

        var history = telemetryRepository.findByNode_IdOrderByMeasuredAtDesc(node.getId(),
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertEquals(1, history.getTotalElements());
        assertEquals(TelemetrySeverity.WARNING, history.getContent().get(0).getSeverity());
        assertEquals(1, history.getContent().get(0).getAnomalies().size());
    }
}
