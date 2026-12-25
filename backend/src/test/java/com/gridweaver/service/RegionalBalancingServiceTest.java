package com.gridweaver.service;

import com.gridweaver.dto.PowerTransferResponseDTO;
import com.gridweaver.dto.ZonePowerDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegionalBalancingServiceTest {
    private final RegionalBalancingService service = new RegionalBalancingService();

    @Test
    void transfersOnlyAvailableSurplus() {
        PowerTransferResponseDTO result = service.balancePower(
                new ZonePowerDTO("North", 90.0, 40.0),
                new ZonePowerDTO("South", 30.0, 70.0));
        assertEquals(40.0, result.getTransferredPower());
        assertEquals("SUCCESS", result.getStatus());
    }

    @Test
    void reportsNoSurplusWhenSourceIsInDeficit() {
        PowerTransferResponseDTO result = service.balancePower(
                new ZonePowerDTO("North", 20.0, 50.0),
                new ZonePowerDTO("South", 30.0, 70.0));
        assertEquals(0.0, result.getTransferredPower());
        assertEquals("NO_SURPLUS", result.getStatus());
    }
}
