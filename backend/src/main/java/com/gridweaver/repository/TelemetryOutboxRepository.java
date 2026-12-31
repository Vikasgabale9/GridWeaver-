package com.gridweaver.repository;

import com.gridweaver.entity.TelemetryOutboxEvent;
import com.gridweaver.enums.OutboxEventStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TelemetryOutboxRepository extends JpaRepository<TelemetryOutboxEvent, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select outbox from TelemetryOutboxEvent outbox "
            + "where outbox.status = :status and outbox.nextAttemptAt <= :now "
            + "order by outbox.createdAt asc")
    List<TelemetryOutboxEvent> findReadyForPublishing(
            @Param("status") OutboxEventStatus status,
            @Param("now") Instant now,
            Pageable pageable);
}
