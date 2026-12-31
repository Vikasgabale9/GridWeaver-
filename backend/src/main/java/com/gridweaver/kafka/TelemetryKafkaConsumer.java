package com.gridweaver.kafka;

import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.service.GridUpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TelemetryKafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(TelemetryKafkaConsumer.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final GridUpdateService gridUpdateService;

    public TelemetryKafkaConsumer(SimpMessagingTemplate messagingTemplate, GridUpdateService gridUpdateService) {
        this.messagingTemplate = messagingTemplate;
        this.gridUpdateService = gridUpdateService;
    }

    @KafkaListener(
            topics = "${gridweaver.kafka.telemetry-topic:gridweaver-telemetry-events}",
            groupId = "${spring.kafka.consumer.group-id:gridweaver-group}",
            containerFactory = "telemetryKafkaListenerContainerFactory")
    public void consumeTelemetry(TelemetryEvent event) {
        validate(event);
        messagingTemplate.convertAndSend("/topic/telemetry", event.telemetry());
        gridUpdateService.sendGridUpdate(event.gridUpdate());
        log.debug("Broadcast telemetry event {} for node {}",
                event.eventId(), event.telemetry().nodeId());
    }

    private void validate(TelemetryEvent event) {
        if (event == null || event.eventId() == null || event.occurredAt() == null
                || event.telemetry() == null || event.gridUpdate() == null
                || event.telemetry().nodeId() == null
                || event.gridUpdate().getNodeId() == null) {
            throw new IllegalArgumentException("Malformed telemetry event: required fields are missing");
        }
        if (!event.telemetry().nodeId().equals(event.gridUpdate().getNodeId())) {
            throw new IllegalArgumentException("Telemetry and grid update node IDs must match");
        }
    }
}
