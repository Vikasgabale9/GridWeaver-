package com.gridweaver.kafka;

import com.gridweaver.dto.BatteryEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class BatteryEventConsumer {
    private static final Logger log=LoggerFactory.getLogger(BatteryEventConsumer.class);
    private final SimpMessagingTemplate messaging;
    public BatteryEventConsumer(SimpMessagingTemplate messaging){this.messaging=messaging;}
    @KafkaListener(topics="${gridweaver.kafka.battery-topic:gridweaver-battery-events}",
            groupId="${spring.kafka.consumer.group-id:gridweaver-group}-battery",
            containerFactory="batteryKafkaListenerContainerFactory")
    public void consume(BatteryEventMessage event){
        if(event==null||event.eventId()==null||event.batteryId()==null||event.eventType()==null) throw new IllegalArgumentException("Invalid battery event");
        messaging.convertAndSend("/topic/batteries",event);
        log.debug("Broadcast battery event {} for battery {}",event.eventId(),event.batteryId());
    }
}
