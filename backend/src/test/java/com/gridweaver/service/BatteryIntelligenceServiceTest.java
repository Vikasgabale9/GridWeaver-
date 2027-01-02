package com.gridweaver.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.gridweaver.dto.BatteryTelemetryRequest;
import com.gridweaver.entity.Battery;
import com.gridweaver.entity.BatteryTelemetry;
import com.gridweaver.enums.BatteryState;
import com.gridweaver.enums.BatteryEvent;
import com.gridweaver.kafka.BatteryEventPublisher;
import com.gridweaver.repository.BatteryRepository;
import com.gridweaver.repository.BatteryTelemetryRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BatteryIntelligenceServiceTest {
    @Mock BatteryRepository batteries;
    @Mock BatteryTelemetryRepository telemetry;
    @Mock BatteryEventPublisher publisher;
    BatteryIntelligenceService service;

    @BeforeEach void setUp() {
        service=new BatteryIntelligenceService(batteries,telemetry,publisher,45.0,55.0,0.25);
        lenient().when(batteries.save(any(Battery.class))).thenAnswer(invocation->invocation.getArgument(0));
        lenient().when(telemetry.save(any(BatteryTelemetry.class))).thenAnswer(invocation->invocation.getArgument(0));
    }

    @Test void integratesCurrentToCalculateSocWhenBmsSocIsAbsent() {
        Battery battery=battery();
        battery.setLastTelemetryAt(Instant.parse("2026-01-01T00:00:00Z"));
        BatteryTelemetry previous=new BatteryTelemetry();
        previous.setMeasuredAt(battery.getLastTelemetryAt()); previous.setCurrentA(10.0);
        when(batteries.findById(1L)).thenReturn(Optional.of(battery));
        when(telemetry.findFirstByBatteryIdOrderByMeasuredAtDesc(1L)).thenReturn(Optional.of(previous));
        BatteryTelemetryRequest request=new BatteryTelemetryRequest(50.0,10.0,30.0,null,null,
                Instant.parse("2026-01-01T01:00:00Z"),"TEST");
        var result=service.ingest(1L,request);
        assertEquals(60.0,result.stateOfChargePercent(),0.001);
        assertEquals(BatteryState.CHARGING,result.state());
        verify(publisher).publishBestEffort(any());
    }

    @Test void calculatesSohOnlyFromMeasuredFullCapacity() {
        Battery battery=battery();
        when(batteries.findById(1L)).thenReturn(Optional.of(battery));
        BatteryTelemetryRequest request=new BatteryTelemetryRequest(50.0,0.0,30.0,50.0,85.0,Instant.now(),"BMS");
        var result=service.ingest(1L,request);
        assertEquals(85.0,result.stateOfHealthPercent(),0.001);
    }

    @Test void criticalTemperatureMovesBatteryToFault() {
        Battery battery=battery();
        when(batteries.findById(1L)).thenReturn(Optional.of(battery));
        var result=service.ingest(1L,new BatteryTelemetryRequest(50.0,0.0,58.0,50.0,null,Instant.now(),"TEST"));
        assertEquals(BatteryState.FAULT,result.state());
        assertFalse(result.alerts().isEmpty());
    }

    @Test void rejectsOutOfOrderTelemetry() {
        Battery battery=battery(); battery.setLastTelemetryAt(Instant.now());
        when(batteries.findById(1L)).thenReturn(Optional.of(battery));
        assertThrows(ResponseStatusException.class,()->service.ingest(1L,
                new BatteryTelemetryRequest(50.0,0.0,30.0,50.0,null,Instant.now().minusSeconds(60),"TEST")));
    }

    @Test void rejectsInvalidStateTransition() {
        Battery battery=battery(); battery.setState(BatteryState.CHARGING);
        when(batteries.findById(1L)).thenReturn(Optional.of(battery));
        assertThrows(ResponseStatusException.class,()->service.changeState(1L,BatteryEvent.START_DISCHARGING));
    }

    private Battery battery() {
        Battery battery=new Battery(); battery.setId(1L); battery.setBatteryName("Test Battery");
        battery.setRatedCapacityAh(100.0); battery.setRemainingCapacityAh(50.0);
        battery.setStateOfChargePercent(50.0); battery.setState(BatteryState.IDLE);
        return battery;
    }
}
