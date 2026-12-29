package com.gridweaver.controller;

import com.gridweaver.dto.GridNodeRequest;
import com.gridweaver.dto.GridNodeResponse;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.service.GridNodeService;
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
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/grid-nodes")
@Validated
public class GridNodeController {
    private final GridNodeService service;
    public GridNodeController(GridNodeService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<GridNodeResponse> create(@Valid @RequestBody GridNodeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<GridNodeResponse> search(
            @RequestParam(required = false) GridNodeStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        // Only allow known entity fields in the sort expression.
        if (!sortBy.matches("id|code|name|status|createdAt|updatedAt")) {
            throw new IllegalArgumentException("Unsupported sort field: " + sortBy);
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return service.search(status, q, PageRequest.of(page, size, Sort.by(sortDirection, sortBy)));
    }

    @GetMapping("/{id}")
    public GridNodeResponse getById(@PathVariable @Positive Long id) { return service.getById(id); }

    @PutMapping("/{id}")
    public GridNodeResponse update(@PathVariable @Positive Long id,
                                   @Valid @RequestBody GridNodeRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public GridNodeResponse updateStatus(@PathVariable @Positive Long id,
            @RequestBody Map<String, String> body) {
        String rawStatus = body == null ? null : body.get("status");
        if (rawStatus == null || rawStatus.isBlank()) throw new IllegalArgumentException("status is required");
        try { return service.updateStatus(id, GridNodeStatus.valueOf(rawStatus.trim().toUpperCase())); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("status must be ACTIVE, WARNING, or OFFLINE"); }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) { service.delete(id); }
}
