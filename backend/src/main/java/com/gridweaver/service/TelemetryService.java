package com.gridweaver.service;

import com.gridweaver.dto.TelemetryIngestRequest;
import com.gridweaver.dto.TelemetryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TelemetryService {
    TelemetryResponse ingest(Long nodeId, TelemetryIngestRequest request);
    TelemetryResponse simulate(Long nodeId);
    TelemetryResponse getLatest(Long nodeId);
    Page<TelemetryResponse> getHistory(Long nodeId, Pageable pageable);
}
