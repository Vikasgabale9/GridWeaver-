package com.gridweaver.service;

import com.gridweaver.dto.BatteryEventMessage;
import com.gridweaver.dto.BatteryTelemetryRequest;
import com.gridweaver.dto.BatteryTelemetryResponse;
import com.gridweaver.entity.Battery;
import com.gridweaver.entity.BatteryTelemetry;
import com.gridweaver.enums.BatteryState;
import com.gridweaver.enums.BatteryEvent;
import com.gridweaver.exception.BatteryNotFoundException;
import com.gridweaver.kafka.BatteryEventPublisher;
import com.gridweaver.repository.BatteryRepository;
import com.gridweaver.repository.BatteryTelemetryRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatteryIntelligenceService {
    private final BatteryRepository batteries;
    private final BatteryTelemetryRepository telemetry;
    private final BatteryEventPublisher publisher;
    private final double warningTemperatureC;
    private final double criticalTemperatureC;
    private final double currentDeadbandA;

    public BatteryIntelligenceService(BatteryRepository batteries, BatteryTelemetryRepository telemetry,
            BatteryEventPublisher publisher,
            @Value("${gridweaver.battery.warning-temperature-c:45}") double warningTemperatureC,
            @Value("${gridweaver.battery.critical-temperature-c:55}") double criticalTemperatureC,
            @Value("${gridweaver.battery.current-deadband-a:0.25}") double currentDeadbandA) {
        this.batteries=batteries; this.telemetry=telemetry; this.publisher=publisher;
        this.warningTemperatureC=warningTemperatureC; this.criticalTemperatureC=criticalTemperatureC;
        this.currentDeadbandA=currentDeadbandA;
    }

    @Transactional
    public BatteryTelemetryResponse ingest(Long batteryId, BatteryTelemetryRequest request) {
        Battery battery=findBattery(batteryId);
        Instant measuredAt=request.measuredAt()==null?Instant.now():request.measuredAt();
        if (measuredAt.isAfter(Instant.now().plusSeconds(300))) throw new IllegalArgumentException("measuredAt cannot be more than five minutes in the future");
        if (battery.getLastTelemetryAt()!=null && !measuredAt.isAfter(battery.getLastTelemetryAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Battery telemetry must be newer than the previous reading");
        }

        Double soc=request.stateOfChargePercent();
        if (soc!=null) {
            battery.setStateOfChargePercent(soc);
            if (battery.getRatedCapacityAh()!=null) battery.setRemainingCapacityAh(battery.getRatedCapacityAh()*soc/100.0);
        } else {
            if (battery.getRatedCapacityAh()==null || battery.getRemainingCapacityAh()==null) {
                throw new IllegalArgumentException("Configure ratedCapacityAh and remainingCapacityAh or provide stateOfChargePercent from the BMS");
            }
            BatteryTelemetry previous=telemetry.findFirstByBatteryIdOrderByMeasuredAtDesc(batteryId).orElse(null);
            if (previous!=null) {
                double hours=Duration.between(previous.getMeasuredAt(),measuredAt).toMillis()/3_600_000.0;
                double averageCurrent=(previous.getCurrentA()+request.currentA())/2.0;
                double remaining=battery.getRemainingCapacityAh()+averageCurrent*hours;
                remaining=Math.max(0.0,Math.min(battery.getRatedCapacityAh(),remaining));
                battery.setRemainingCapacityAh(remaining);
            }
            battery.setStateOfChargePercent(round(100.0*battery.getRemainingCapacityAh()/battery.getRatedCapacityAh()));
        }

        if (request.measuredFullCapacityAh()!=null) {
            if (battery.getRatedCapacityAh()==null) throw new IllegalArgumentException("ratedCapacityAh must be configured before calculating state of health");
            if (request.measuredFullCapacityAh()>battery.getRatedCapacityAh()*1.20) throw new IllegalArgumentException("Measured full capacity cannot exceed 120% of rated capacity");
            battery.setStateOfHealthPercent(round(100.0*request.measuredFullCapacityAh()/battery.getRatedCapacityAh()));
        }

        battery.setVoltage(request.voltage());
        battery.setTemperatureC(request.temperatureC());
        battery.setLastTelemetryAt(measuredAt);
        List<String> alerts=new ArrayList<>();
        if (request.temperatureC()>=criticalTemperatureC) {
            alerts.add("CRITICAL: Battery temperature exceeded the critical threshold");
            battery.setState(BatteryState.FAULT);
        } else {
            if (request.temperatureC()>=warningTemperatureC) alerts.add("WARNING: Battery temperature exceeded the warning threshold");
            if (battery.getState()!=BatteryState.FAULT) {
                if (request.currentA()>currentDeadbandA) battery.setState(BatteryState.CHARGING);
                else if (request.currentA() < -currentDeadbandA) battery.setState(BatteryState.DISCHARGING);
                else battery.setState(BatteryState.IDLE);
            }
        }
        if (battery.getStateOfChargePercent()!=null && battery.getStateOfChargePercent()<=5.0) alerts.add("CRITICAL: State of charge is at or below 5%");
        else if (battery.getStateOfChargePercent()!=null && battery.getStateOfChargePercent()<=15.0) alerts.add("WARNING: State of charge is at or below 15%");
        if (battery.getStateOfHealthPercent()!=null && battery.getStateOfHealthPercent()<70.0) alerts.add("WARNING: Battery state of health is below 70%");

        batteries.save(battery);
        BatteryTelemetry sample=new BatteryTelemetry();
        sample.setBatteryId(batteryId); sample.setVoltage(request.voltage()); sample.setCurrentA(request.currentA());
        sample.setTemperatureC(request.temperatureC()); sample.setStateOfChargePercent(battery.getStateOfChargePercent());
        sample.setStateOfHealthPercent(battery.getStateOfHealthPercent()); sample.setState(battery.getState().name());
        sample.setAlerts(alerts); sample.setSource(request.source()==null||request.source().isBlank()?"BMS":request.source().trim().toUpperCase());
        sample.setMeasuredAt(measuredAt); sample.setReceivedAt(Instant.now());
        BatteryTelemetry saved=telemetry.save(sample);
        BatteryEventMessage event=new BatteryEventMessage(UUID.randomUUID(),"BATTERY_TELEMETRY_UPDATED",batteryId,
                battery.getBatteryName(),battery.getState(),battery.getStateOfChargePercent(),battery.getStateOfHealthPercent(),
                battery.getTemperatureC(),alerts,Instant.now());
        publisher.publishBestEffort(event);
        return response(saved,battery);
    }

    @Transactional(readOnly=true)
    public BatteryTelemetryResponse latest(Long batteryId) {
        Battery battery=findBattery(batteryId);
        return telemetry.findFirstByBatteryIdOrderByMeasuredAtDesc(batteryId)
                .map(sample->response(sample,battery)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No battery telemetry found"));
    }

    @Transactional(readOnly=true)
    public Page<BatteryTelemetryResponse> history(Long batteryId, Pageable pageable) {
        Battery battery=findBattery(batteryId);
        return telemetry.findByBatteryIdOrderByMeasuredAtDesc(batteryId,pageable).map(sample->response(sample,battery));
    }

    @Transactional
    public BatteryState changeState(Long batteryId, BatteryEvent action) {
        Battery battery=findBattery(batteryId);
        if (action == null) throw new IllegalArgumentException("Battery action is required");
        BatteryState current=battery.getState()==null?BatteryState.IDLE:battery.getState();
        BatteryState next=switch(action) {
            case START_CHARGING -> { if(current!=BatteryState.IDLE) throw invalidTransition(current,action); yield BatteryState.CHARGING; }
            case STOP_CHARGING -> { if(current!=BatteryState.CHARGING) throw invalidTransition(current,action); yield BatteryState.IDLE; }
            case START_DISCHARGING -> { if(current!=BatteryState.IDLE) throw invalidTransition(current,action); yield BatteryState.DISCHARGING; }
            case STOP_DISCHARGING -> { if(current!=BatteryState.DISCHARGING) throw invalidTransition(current,action); yield BatteryState.IDLE; }
            case DETECT_FAULT -> { if(current==BatteryState.FAULT) throw invalidTransition(current,action); yield BatteryState.FAULT; }
            case RESET -> { if(current!=BatteryState.FAULT) throw invalidTransition(current,action); if(battery.getTemperatureC()!=null && battery.getTemperatureC()>=warningTemperatureC) throw new ResponseStatusException(HttpStatus.CONFLICT,"Battery temperature must return below the warning threshold before reset"); yield BatteryState.IDLE; }
        };
        if(next==BatteryState.CHARGING && battery.getStateOfChargePercent()!=null && battery.getStateOfChargePercent()>=99.5) throw new ResponseStatusException(HttpStatus.CONFLICT,"Battery is already effectively full");
        if(next==BatteryState.DISCHARGING && battery.getStateOfChargePercent()!=null && battery.getStateOfChargePercent()<=1.0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Battery is depleted and cannot discharge");
        battery.setState(next); batteries.save(battery);
        publisher.publishBestEffort(new BatteryEventMessage(UUID.randomUUID(),"BATTERY_STATE_CHANGED",batteryId,battery.getBatteryName(),next,
                battery.getStateOfChargePercent(),battery.getStateOfHealthPercent(),battery.getTemperatureC(),List.of(),Instant.now()));
        return next;
    }

    private ResponseStatusException invalidTransition(BatteryState state,BatteryEvent action) { return new ResponseStatusException(HttpStatus.CONFLICT,"Action "+action+" is not allowed from battery state "+state); }
    private Battery findBattery(Long id) { return batteries.findById(id).orElseThrow(()->new BatteryNotFoundException("Battery not found with ID: "+id)); }
    private BatteryTelemetryResponse response(BatteryTelemetry t,Battery b) { return new BatteryTelemetryResponse(t.getId(),b.getId(),b.getBatteryName(),t.getVoltage(),t.getCurrentA(),t.getTemperatureC(),t.getStateOfChargePercent(),t.getStateOfHealthPercent(),BatteryState.valueOf(t.getState()),t.getAlerts(),t.getSource(),t.getMeasuredAt(),t.getReceivedAt()); }
    private double round(double value) { return Math.round(value*100.0)/100.0; }
}
