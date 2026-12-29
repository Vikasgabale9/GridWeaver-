package com.gridweaver.controller;

import com.gridweaver.dto.TelemetryIngestRequest;
import com.gridweaver.dto.TelemetryResponse;
import com.gridweaver.service.TelemetryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telemetry")
@Validated
public class TelemetryController {
    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping("/nodes/{nodeId}/readings")
    public ResponseEntity<TelemetryResponse> ingest(@PathVariable @Positive Long nodeId,
            @Valid @RequestBody TelemetryIngestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(telemetryService.ingest(nodeId, request));
    }

    @PostMapping("/nodes/{nodeId}/simulate")
    public ResponseEntity<TelemetryResponse> simulate(@PathVariable @Positive Long nodeId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(telemetryService.simulate(nodeId));
    }

    @GetMapping("/nodes/{nodeId}/latest")
    public TelemetryResponse latest(@PathVariable @Positive Long nodeId) {
        return telemetryService.getLatest(nodeId);
    }

    @GetMapping("/nodes/{nodeId}/readings")
    public Page<TelemetryResponse> history(@PathVariable @Positive Long nodeId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return telemetryService.getHistory(nodeId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "measuredAt")));
    }
}
