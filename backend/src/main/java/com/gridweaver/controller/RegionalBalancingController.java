package com.gridweaver.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.gridweaver.dto.PowerTransferResponseDTO;
import com.gridweaver.dto.ZonePowerDTO;
import com.gridweaver.service.RegionalBalancingService;

@RestController
@RequestMapping("/balancing")
public class RegionalBalancingController {

    private final RegionalBalancingService regionalBalancingService;

    public RegionalBalancingController(
            RegionalBalancingService regionalBalancingService) {

        this.regionalBalancingService =
                regionalBalancingService;
    }

    @PostMapping
    public PowerTransferResponseDTO balancePower(
            @Valid @RequestBody ZonePowerDTO[] zones) {

        if (zones == null || zones.length != 2 || Arrays.stream(zones).anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Exactly two non-null zone records are required");
        }
        if (zones[0].getZoneName().equalsIgnoreCase(zones[1].getZoneName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Source and target zones must be different");
        }

        ZonePowerDTO sourceZone = zones[0];
        ZonePowerDTO targetZone = zones[1];

        return regionalBalancingService.balancePower(
                sourceZone,
                targetZone
        );
    }
}