package com.gridweaver.repository;

import com.gridweaver.entity.GridNode;
import com.gridweaver.enums.GridNodeStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class GridNodeRepositoryTest {
    @Autowired private GridNodeRepository repository;

    @Test void searchFiltersByStatusAndCodeOrNameAndReturnsPage() {
        repository.save(node("HYD-001", "Hyderabad North", GridNodeStatus.ACTIVE));
        repository.save(node("HYD-002", "Hyderabad South", GridNodeStatus.WARNING));
        repository.save(node("BLR-001", "Bengaluru Central", GridNodeStatus.ACTIVE));
        Page<GridNode> result = repository.search(GridNodeStatus.ACTIVE, "hyd", PageRequest.of(0, 1));
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalElements());
        assertEquals("HYD-001", result.getContent().get(0).getCode());
    }

    private GridNode node(String code, String name, GridNodeStatus status) {
        GridNode node = new GridNode();
        node.setCode(code); node.setName(name); node.setLatitude(17.0);
        node.setLongitude(78.0); node.setStatus(status);
        return node;
    }
}
