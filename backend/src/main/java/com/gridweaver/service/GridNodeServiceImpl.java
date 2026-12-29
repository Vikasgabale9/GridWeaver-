package com.gridweaver.service;

import com.gridweaver.dto.GridNodeRequest;
import com.gridweaver.dto.GridNodeResponse;
import com.gridweaver.entity.GridNode;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.exception.DuplicateResourceException;
import com.gridweaver.exception.ResourceNotFoundException;
import com.gridweaver.repository.GridNodeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class GridNodeServiceImpl implements GridNodeService {
    private final GridNodeRepository repository;

    public GridNodeServiceImpl(GridNodeRepository repository) { this.repository = repository; }

    @Override
    public GridNodeResponse create(GridNodeRequest request) {
        String code = normalizeCode(request.getCode());
        if (repository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Grid node code already exists: " + code);
        }
        GridNode node = new GridNode();
        apply(node, request);
        node.setCode(code);
        return toResponse(repository.save(node));
    }

    @Override
    @Transactional(readOnly = true)
    public GridNodeResponse getById(Long id) {
        return toResponse(findNode(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GridNodeResponse> search(GridNodeStatus status, String query, Pageable pageable) {
        String normalizedQuery = StringUtils.hasText(query) ? query.trim() : null;
        return repository.search(status, normalizedQuery, pageable).map(this::toResponse);
    }

    @Override
    public GridNodeResponse update(Long id, GridNodeRequest request) {
        GridNode node = findNode(id);
        String code = normalizeCode(request.getCode());
        if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("Grid node code already exists: " + code);
        }
        apply(node, request);
        node.setCode(code);
        return toResponse(repository.save(node));
    }

    @Override
    public GridNodeResponse updateStatus(Long id, GridNodeStatus status) {
        if (status == null) throw new IllegalArgumentException("Grid node status is required");
        GridNode node = findNode(id);
        node.setStatus(status);
        return toResponse(repository.save(node));
    }

    @Override
    public void delete(Long id) {
        GridNode node = findNode(id);
        repository.delete(node);
    }

    private GridNode findNode(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grid node not found with ID: " + id));
    }

    private void apply(GridNode node, GridNodeRequest request) {
        node.setName(request.getName().trim());
        node.setLatitude(request.getLatitude());
        node.setLongitude(request.getLongitude());
        node.setStatus(request.getStatus() == null ? GridNodeStatus.ACTIVE : request.getStatus());
        node.setDescription(StringUtils.hasText(request.getDescription()) ? request.getDescription().trim() : null);
        node.setRatedCapacityKw(request.getRatedCapacityKw());
    }

    private String normalizeCode(String code) { return code.trim().toUpperCase(); }

    private GridNodeResponse toResponse(GridNode node) {
        return new GridNodeResponse(node.getId(), node.getCode(), node.getName(),
                node.getLatitude(), node.getLongitude(), node.getStatus(),
                node.getDescription(), node.getRatedCapacityKw(),
                node.getCreatedAt(), node.getUpdatedAt());
    }
}
