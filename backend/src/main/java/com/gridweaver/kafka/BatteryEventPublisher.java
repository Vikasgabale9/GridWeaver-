package com.gridweaver.kafka;

import com.gridweaver.dto.BatteryEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BatteryEventPublisher {
    private static final Logger log=LoggerFactory.getLogger(BatteryEventPublisher.class);
    private final KafkaTemplate<String,BatteryEventMessage> template;
    private final String topic;
    public BatteryEventPublisher(KafkaTemplate<String,BatteryEventMessage> template,
            @Value("${gridweaver.kafka.battery-topic:gridweaver-battery-events}") String topic){this.template=template;this.topic=topic;}
    public void publishBestEffort(BatteryEventMessage event){
        template.send(topic,String.valueOf(event.batteryId()),event).whenComplete((result,error)->{
            if(error!=null) log.error("Failed to publish battery event {} for battery {}",event.eventId(),event.batteryId(),error);
            else log.debug("Published battery event {} to {}",event.eventId(),topic);
        });
    }
}
