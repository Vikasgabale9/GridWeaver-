package com.gridweaver.kafka;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;

import com.gridweaver.dto.BatteryEventMessage;
import com.gridweaver.enums.BatteryState;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

class BatteryEventConsumerTest {
    @Test void broadcastsValidatedBatteryEvent() {
        SimpMessagingTemplate messaging = mock(SimpMessagingTemplate.class);
        BatteryEventConsumer consumer = new BatteryEventConsumer(messaging);
        BatteryEventMessage event = new BatteryEventMessage(UUID.randomUUID(), "BATTERY_STATE_CHANGED", 7L,
                "Battery 7", BatteryState.CHARGING, 65.0, 92.0, 35.0, List.of(), Instant.now());
        consumer.consume(event);
        verify(messaging).convertAndSend("/topic/batteries", event);
    }

    @Test void rejectsMalformedBatteryEvent() {
        BatteryEventConsumer consumer = new BatteryEventConsumer(mock(SimpMessagingTemplate.class));
        assertThrows(IllegalArgumentException.class, () -> consumer.consume(null));
    }
}
