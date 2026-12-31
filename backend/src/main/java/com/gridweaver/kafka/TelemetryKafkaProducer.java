package com.gridweaver.kafka;

import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.exception.TelemetryEventPublishingException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TelemetryKafkaProducer {
    private static final Logger log = LoggerFactory.getLogger(TelemetryKafkaProducer.class);

    private final KafkaTemplate<String, TelemetryEvent> kafkaTemplate;
    private final String telemetryTopic;
    private final long sendTimeoutMs;

    public TelemetryKafkaProducer(
            KafkaTemplate<String, TelemetryEvent> kafkaTemplate,
            @Value("${gridweaver.kafka.telemetry-topic:gridweaver-telemetry-events}") String telemetryTopic,
            @Value("${gridweaver.kafka.producer-send-timeout-ms:15000}") long sendTimeoutMs) {
        this.kafkaTemplate = kafkaTemplate;
        this.telemetryTopic = telemetryTopic;
        this.sendTimeoutMs = sendTimeoutMs;
    }

    /**
     * Waits for the broker acknowledgement. The caller's database transaction
     * can therefore roll back if Kafka cannot accept the event, avoiding a
     * silently persisted reading with no corresponding real-time event.
     */
    public void publish(TelemetryEvent event) {
        if (event == null || event.telemetry() == null || event.telemetry().nodeId() == null) {
            throw new IllegalArgumentException("A telemetry event with a node ID is required");
        }

        String key = String.valueOf(event.telemetry().nodeId());
        try {
            kafkaTemplate.send(telemetryTopic, key, event).get(sendTimeoutMs, TimeUnit.MILLISECONDS);
            log.debug("Kafka acknowledged telemetry event {} for node {}", event.eventId(), key);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new TelemetryEventPublishingException("Interrupted while publishing telemetry event", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new TelemetryEventPublishingException(
                    "Kafka did not acknowledge telemetry event " + event.eventId(), exception);
        } catch (RuntimeException exception) {
            throw new TelemetryEventPublishingException(
                    "Kafka producer could not send telemetry event " + event.eventId(), exception);
        }
    }
}
