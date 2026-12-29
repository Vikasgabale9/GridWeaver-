package com.gridweaver.service;

import com.gridweaver.dto.GridNodeRequest;
import com.gridweaver.dto.GridNodeResponse;
import com.gridweaver.entity.GridNode;
import com.gridweaver.enums.GridNodeStatus;
import com.gridweaver.exception.DuplicateResourceException;
import com.gridweaver.exception.ResourceNotFoundException;
import com.gridweaver.repository.GridNodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GridNodeServiceImplTest {
    @Mock private GridNodeRepository repository;
    private GridNodeServiceImpl service;

    @BeforeEach void setUp() { service = new GridNodeServiceImpl(repository); }

    private GridNodeRequest request() {
        GridNodeRequest r = new GridNodeRequest();
        r.setCode("hyd-sub-01"); r.setName("Hyderabad Substation");
        r.setLatitude(17.385); r.setLongitude(78.4867);
        r.setStatus(GridNodeStatus.ACTIVE); r.setRatedCapacityKw(250.0);
        return r;
    }

    @Test void createNormalizesCodeAndPersistsNode() {
        when(repository.existsByCodeIgnoreCase("HYD-SUB-01")).thenReturn(false);
        when(repository.save(any(GridNode.class))).thenAnswer(inv -> {
            GridNode n = inv.getArgument(0); n.setId(10L); n.setCreatedAt(Instant.now()); n.setUpdatedAt(Instant.now()); return n;
        });
        GridNodeResponse response = service.create(request());
        assertEquals(10L, response.id());
        assertEquals("HYD-SUB-01", response.code());
        assertEquals("Hyderabad Substation", response.name());
        verify(repository).save(any(GridNode.class));
    }

    @Test void createRejectsDuplicateCode() {
        when(repository.existsByCodeIgnoreCase("HYD-SUB-01")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.create(request()));
        verify(repository, never()).save(any());
    }

    @Test void getMissingNodeReturnsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test void updateStatusPersistsNewStatus() {
        GridNode node = new GridNode(); node.setId(1L); node.setCode("N1"); node.setName("Node 1");
        node.setLatitude(17.0); node.setLongitude(78.0); node.setCreatedAt(Instant.now()); node.setUpdatedAt(Instant.now());
        when(repository.findById(1L)).thenReturn(Optional.of(node));
        when(repository.save(any(GridNode.class))).thenAnswer(inv -> inv.getArgument(0));
        GridNodeResponse response = service.updateStatus(1L, GridNodeStatus.WARNING);
        assertEquals(GridNodeStatus.WARNING, response.status());
    }

    @Test void updateRejectsCodeAlreadyUsedByAnotherNode() {
        GridNode node = new GridNode(); node.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(node));
        when(repository.existsByCodeIgnoreCaseAndIdNot("HYD-SUB-01", 1L)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.update(1L, request()));
        verify(repository, never()).save(any(GridNode.class));
    }

    @Test void deleteRemovesExistingNode() {
        GridNode node = new GridNode(); node.setId(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(node));
        service.delete(3L);
        verify(repository).delete(node);
    }

    @Test void deleteMissingNodeReturnsNotFound() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(7L));
        verify(repository, never()).delete(any(GridNode.class));
    }
}
