package com.gridweaver.service;

import com.gridweaver.dto.GridNodeRequest;
import com.gridweaver.dto.GridNodeResponse;
import com.gridweaver.enums.GridNodeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GridNodeService {
    GridNodeResponse create(GridNodeRequest request);
    GridNodeResponse getById(Long id);
    Page<GridNodeResponse> search(GridNodeStatus status, String query, Pageable pageable);
    GridNodeResponse update(Long id, GridNodeRequest request);
    GridNodeResponse updateStatus(Long id, GridNodeStatus status);
    void delete(Long id);
}
