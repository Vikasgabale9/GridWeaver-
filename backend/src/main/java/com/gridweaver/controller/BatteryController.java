package com.gridweaver.controller;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.gridweaver.entity.Battery;
import com.gridweaver.service.BatteryService;
import com.gridweaver.dto.BatteryDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/battery")
@Validated
public class BatteryController {
	private static final Logger logger = LoggerFactory.getLogger(BatteryController.class);
	public BatteryController() {
		logger.info("BatteryController Loaded");
	}

    @Autowired
    private BatteryService batteryService;

    @PostMapping
    public ResponseEntity<BatteryDTO> saveBattery(@Valid @RequestBody BatteryDTO batteryDTO) {

        logger.info("Received request to save battery: {}", batteryDTO.getBatteryName());

        BatteryDTO savedBattery = batteryService.saveBattery(batteryDTO);

        logger.info("Battery saved successfully with ID: {}", savedBattery.getId());

        return new ResponseEntity<>(savedBattery, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BatteryDTO>> getAllBatteries() {

        logger.info("Received request to fetch all batteries");

        List<BatteryDTO> batteries = batteryService.getAllBatteries();

        logger.info("Fetched {} batteries", batteries.size());

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/type/{batteryType}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByType(
            @PathVariable String batteryType) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByType(batteryType);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/name/{batteryName}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByName(
            @PathVariable String batteryName) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByName(batteryName);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/capacity/{capacity}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByCapacityGreaterThan(
            @PathVariable Double capacity) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByCapacityGreaterThan(capacity);

        return ResponseEntity.ok(batteries);
    }
    
    
    @PutMapping("/{id}")
    public ResponseEntity<BatteryDTO> updateBattery(@PathVariable @Positive Long id,
                                                    @Valid @RequestBody Battery battery) {

        BatteryDTO updatedBattery = batteryService.updateBattery(id, battery);

        return ResponseEntity.ok(updatedBattery);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBattery(@PathVariable @Positive Long id) {

        batteryService.deleteBattery(id);

        return ResponseEntity.ok("Battery deleted successfully.");
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BatteryDTO> getBatteryById(@PathVariable @Positive Long id) {

        BatteryDTO battery = batteryService.getBatteryById(id);

        return ResponseEntity.ok(battery);
    }
    
    @GetMapping("/sorted/capacity")
    public ResponseEntity<List<BatteryDTO>> getAllBatteriesSortedByCapacity() {

        List<BatteryDTO> batteries =
                batteryService.getAllBatteriesSortedByCapacity();

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/sorted/capacity/desc")
    public ResponseEntity<List<BatteryDTO>> getAllBatteriesSortedByCapacityDesc() {

        List<BatteryDTO> batteries =
                batteryService.getAllBatteriesSortedByCapacityDesc();

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/page")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByPage(
            @RequestParam int page,
            @RequestParam int size) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByPage(page, size);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/capacity/less/{capacity}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByCapacityLessThan(
            @PathVariable Double capacity) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByCapacityLessThan(capacity);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/capacity/between/{minCapacity}/{maxCapacity}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByCapacityBetween(
            @PathVariable Double minCapacity,
            @PathVariable Double maxCapacity) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByCapacityBetween(minCapacity, maxCapacity);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/search/{batteryName}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByBatteryNameContaining(
            @PathVariable String batteryName) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByBatteryNameContaining(batteryName);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/search/start/{batteryName}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByBatteryNameStartingWith(
            @PathVariable String batteryName) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByBatteryNameStartingWith(batteryName);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/search/end/{batteryName}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByBatteryNameEndingWith(
            @PathVariable String batteryName) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByBatteryNameEndingWith(batteryName);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/search/ignorecase/{batteryName}")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByBatteryNameContainingIgnoreCase(
            @PathVariable String batteryName) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByBatteryNameContainingIgnoreCase(batteryName);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/search/type/{batteryType}/capacity/asc")
    public ResponseEntity<List<BatteryDTO>> getBatteriesByBatteryTypeOrderByCapacityAsc(
            @PathVariable String batteryType) {

        List<BatteryDTO> batteries =
                batteryService.getBatteriesByBatteryTypeOrderByCapacityAsc(batteryType);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/jpql/capacity/{capacity}")
    public ResponseEntity<List<BatteryDTO>> findBatteriesWithCapacityGreaterThan(
            @PathVariable Double capacity) {

        List<BatteryDTO> batteries =
                batteryService.findBatteriesWithCapacityGreaterThan(capacity);

        return ResponseEntity.ok(batteries);
    }
    
    @GetMapping("/native/capacity/{capacity}")
    public ResponseEntity<List<BatteryDTO>> findBatteriesByCapacityNative(
            @PathVariable Double capacity) {

        List<BatteryDTO> batteries =
                batteryService.findBatteriesByCapacityNative(capacity);

        return ResponseEntity.ok(batteries);
    }
    
    
    
    }
