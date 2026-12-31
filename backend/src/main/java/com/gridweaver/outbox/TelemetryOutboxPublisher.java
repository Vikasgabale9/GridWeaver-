package com.gridweaver.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.entity.TelemetryOutboxEvent;
import com.gridweaver.enums.OutboxEventStatus;
import com.gridweaver.kafka.TelemetryKafkaProducer;
import com.gridweaver.repository.TelemetryOutboxRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TelemetryOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(TelemetryOutboxPublisher.class);

    private final TelemetryOutboxRepository repository;
    private final TelemetryKafkaProducer producer;
    private final ObjectMapper objectMapper;
    private final int batchSize;
    private final int maxAttempts;
    private final long baseRetryDelayMs;

    public TelemetryOutboxPublisher(
            TelemetryOutboxRepository repository,
            TelemetryKafkaProducer producer,
            ObjectMapper objectMapper,
            @Value("${gridweaver.kafka.outbox-batch-size:20}") int batchSize,
            @Value("${gridweaver.kafka.outbox-max-attempts:10}") int maxAttempts,
            @Value("${gridweaver.kafka.outbox-retry-delay-ms:2000}") long baseRetryDelayMs) {
        this.repository = repository;
        this.producer = producer;
        this.objectMapper = objectMapper;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
        this.baseRetryDelayMs = baseRetryDelayMs;
    }

    @Scheduled(fixedDelayString = "${gridweaver.kafka.outbox-poll-interval-ms:1000}")
    @Transactional
    public void publishPendingEvents() {
        List<TelemetryOutboxEvent> pending = repository.findReadyForPublishing(
                OutboxEventStatus.PENDING, Instant.now(), PageRequest.of(0, batchSize));
        for (TelemetryOutboxEvent outboxEvent : pending) {
            try {
                TelemetryEvent event = objectMapper.readValue(outboxEvent.getPayload(), TelemetryEvent.class);
                producer.publish(event);
                outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                outboxEvent.setPublishedAt(Instant.now());
                outboxEvent.setLastError(null);
            } catch (Exception exception) {
                int attempts = outboxEvent.getAttempts() + 1;
                outboxEvent.setAttempts(attempts);
                outboxEvent.setLastError(abbreviate(exception.getMessage()));
                if (attempts >= maxAttempts) {
                    outboxEvent.setStatus(OutboxEventStatus.FAILED);
                    log.error("Telemetry outbox event {} exhausted {} attempts", outboxEvent.getEventId(), attempts, exception);
                } else {
                    long multiplier = 1L << Math.min(attempts - 1, 10);
                    outboxEvent.setNextAttemptAt(Instant.now().plusMillis(baseRetryDelayMs * multiplier));
                    log.warn("Telemetry outbox event {} failed; retry {}/{} scheduled",
                            outboxEvent.getEventId(), attempts, maxAttempts, exception);
                }
                // Stop this batch on a broker outage instead of waiting on every queued event.
                if (exception instanceof com.gridweaver.exception.TelemetryEventPublishingException) {
                    break;
                }
            }
        }
    }

    private String abbreviate(String message) {
        if (message == null || message.isBlank()) return "Unknown publishing error";
        return message.length() <= 950 ? message : message.substring(0, 950);
    }
}
