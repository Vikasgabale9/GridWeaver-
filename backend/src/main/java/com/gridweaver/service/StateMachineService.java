package com.gridweaver.service;

import com.gridweaver.enums.BatteryState;
import com.gridweaver.enums.BatteryEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Backward-compatible facade; transitions are validated and persisted by BatteryIntelligenceService. */
@Service
public class StateMachineService {
    private static final Logger logger = LoggerFactory.getLogger(StateMachineService.class);
    private final BatteryIntelligenceService batteryIntelligenceService;

    public StateMachineService(BatteryIntelligenceService batteryIntelligenceService) {
        this.batteryIntelligenceService = batteryIntelligenceService;
    }

    /** Legacy operation retained for existing callers; it only starts charging from IDLE. */
    public void printCurrentState(Long batteryId) {
        BatteryState state = batteryIntelligenceService.changeState(batteryId, BatteryEvent.START_CHARGING);
        logger.info("Battery {} transitioned to {}", batteryId, state);
    }
}
