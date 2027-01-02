package com.gridweaver.controller;

import com.gridweaver.dto.BatteryTelemetryRequest;
import com.gridweaver.dto.BatteryTelemetryResponse;
import com.gridweaver.enums.BatteryState;
import com.gridweaver.enums.BatteryEvent;
import com.gridweaver.service.BatteryIntelligenceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/battery/{batteryId}/intelligence")
@Validated
public class BatteryIntelligenceController {
    private final BatteryIntelligenceService service;
    public BatteryIntelligenceController(BatteryIntelligenceService service){this.service=service;}

    @PostMapping("/telemetry")
    public ResponseEntity<BatteryTelemetryResponse> ingest(@PathVariable @Positive Long batteryId,
            @Valid @RequestBody BatteryTelemetryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ingest(batteryId,request));
    }
    @PostMapping("/simulate")
    public ResponseEntity<BatteryTelemetryResponse> simulate(@PathVariable @Positive Long batteryId) {
        ThreadLocalRandom r=ThreadLocalRandom.current();
        BatteryTelemetryRequest request=new BatteryTelemetryRequest(
                Math.round(r.nextDouble(46.0,54.0)*100.0)/100.0,
                Math.round(r.nextDouble(-18.0,22.0)*100.0)/100.0,
                Math.round(r.nextDouble(27.0,53.0)*100.0)/100.0,
                Math.round(r.nextDouble(20.0,96.0)*100.0)/100.0,
                null,null,"SIMULATOR");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ingest(batteryId,request));
    }
    @GetMapping("/latest")
    public BatteryTelemetryResponse latest(@PathVariable @Positive Long batteryId){return service.latest(batteryId);}
    @GetMapping("/history")
    public Page<BatteryTelemetryResponse> history(@PathVariable @Positive Long batteryId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        if(page<0||size<1||size>100) throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        return service.history(batteryId,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"measuredAt")));
    }
    @PatchMapping("/state")
    public BatteryState changeState(@PathVariable @Positive Long batteryId,@Valid @RequestBody StateActionRequest request){
        return service.changeState(batteryId,request.action());
    }
    public record StateActionRequest(@NotNull BatteryEvent action) { }
}
