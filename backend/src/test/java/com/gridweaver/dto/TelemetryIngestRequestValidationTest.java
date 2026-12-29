package com.gridweaver.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gridweaver.enums.TelemetryPhase;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TelemetryIngestRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidSinglePhaseMeasurement() {
        TelemetryIngestRequest request = validRequest();
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsOutOfRangePowerFactorAndMissingPhaseType() {
        TelemetryIngestRequest request = validRequest();
        request.setPowerFactor(1.25);
        request.setPhaseType(null);
        Set<String> fields = validator.validate(request).stream()
                .map(error -> error.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
        assertFalse(fields.isEmpty());
        assertTrue(fields.contains("powerFactor"));
        assertTrue(fields.contains("phaseType"));
    }

    private TelemetryIngestRequest validRequest() {
        TelemetryIngestRequest request = new TelemetryIngestRequest();
        request.setVoltage(230.0);
        request.setCurrent(10.0);
        request.setPowerFactor(0.95);
        request.setFrequency(50.0);
        request.setTemperature(35.0);
        request.setPhaseType(TelemetryPhase.SINGLE_PHASE);
        return request;
    }
}
