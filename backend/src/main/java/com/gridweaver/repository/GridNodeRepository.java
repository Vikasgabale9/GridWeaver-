package com.gridweaver.repository;

import com.gridweaver.entity.GridNode;
import com.gridweaver.enums.GridNodeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GridNodeRepository extends JpaRepository<GridNode, Long> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Query("select n from GridNode n where " +
            "(:status is null or n.status = :status) and " +
            "(:q is null or lower(n.name) like lower(concat('%', :q, '%')) " +
            "or lower(n.code) like lower(concat('%', :q, '%'))) ")
    Page<GridNode> search(@Param("status") GridNodeStatus status,
                          @Param("q") String query, Pageable pageable);
}
