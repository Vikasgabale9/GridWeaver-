package com.gridweaver.config;

import com.gridweaver.dto.TelemetryEvent;
import com.gridweaver.dto.BatteryEventMessage;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {
    private final String bootstrapServers;
    private final String groupId;
    private final String telemetryTopic;
    private final String deadLetterTopic;
    private final int partitions;
    private final short replicationFactor;
    private final long retryIntervalMs;
    private final long retryAttempts;

    public KafkaConfig(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id:gridweaver-group}") String groupId,
            @Value("${gridweaver.kafka.telemetry-topic:gridweaver-telemetry-events}") String telemetryTopic,
            @Value("${gridweaver.kafka.dead-letter-topic:gridweaver-telemetry-events.DLT}") String deadLetterTopic,
            @Value("${gridweaver.kafka.partitions:3}") int partitions,
            @Value("${gridweaver.kafka.replication-factor:1}") short replicationFactor,
            @Value("${gridweaver.kafka.retry-interval-ms:1000}") long retryIntervalMs,
            @Value("${gridweaver.kafka.retry-attempts:2}") long retryAttempts) {
        this.bootstrapServers = bootstrapServers;
        this.groupId = groupId;
        this.telemetryTopic = telemetryTopic;
        this.deadLetterTopic = deadLetterTopic;
        this.partitions = partitions;
        this.replicationFactor = replicationFactor;
        this.retryIntervalMs = retryIntervalMs;
        this.retryAttempts = retryAttempts;
    }

    @Bean
    public ProducerFactory<String, TelemetryEvent> telemetryProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        config.put(ProducerConfig.RETRIES_CONFIG, 10);
        config.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);
        config.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120_000);
        config.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30_000);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, TelemetryEvent> telemetryKafkaTemplate() {
        return new KafkaTemplate<>(telemetryProducerFactory());
    }

    @Bean
    public ConsumerFactory<String, TelemetryEvent> telemetryConsumerFactory() {
        JsonDeserializer<TelemetryEvent> valueDeserializer = new JsonDeserializer<>(TelemetryEvent.class);
        valueDeserializer.addTrustedPackages("com.gridweaver.dto");
        valueDeserializer.setUseTypeHeaders(false);
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        config.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 25);
        config.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(),
                new ErrorHandlingDeserializer<>(valueDeserializer));
    }

    @Bean
    public DefaultErrorHandler telemetryKafkaErrorHandler(KafkaTemplate<String, TelemetryEvent> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template,
                (record, exception) -> new TopicPartition(deadLetterTopic, record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer, new FixedBackOff(retryIntervalMs, retryAttempts));
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        return errorHandler;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TelemetryEvent> telemetryKafkaListenerContainerFactory(
            ConsumerFactory<String, TelemetryEvent> telemetryConsumerFactory,
            @Qualifier("telemetryKafkaErrorHandler") DefaultErrorHandler telemetryKafkaErrorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, TelemetryEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(telemetryConsumerFactory);
        factory.setCommonErrorHandler(telemetryKafkaErrorHandler);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    @Bean
    public ProducerFactory<String, BatteryEventMessage> batteryProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        config.put(ProducerConfig.RETRIES_CONFIG, 10);
        config.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, BatteryEventMessage> batteryKafkaTemplate() {
        return new KafkaTemplate<>(batteryProducerFactory());
    }

    @Bean
    public ConsumerFactory<String, BatteryEventMessage> batteryConsumerFactory() {
        JsonDeserializer<BatteryEventMessage> valueDeserializer = new JsonDeserializer<>(BatteryEventMessage.class);
        valueDeserializer.addTrustedPackages("com.gridweaver.dto");
        valueDeserializer.setUseTypeHeaders(false);
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, groupId + "-battery");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(),
                new ErrorHandlingDeserializer<>(valueDeserializer));
    }

    @Bean
    public DefaultErrorHandler batteryKafkaErrorHandler(KafkaTemplate<String, BatteryEventMessage> template,
            @Value("${gridweaver.kafka.battery-dead-letter-topic:gridweaver-battery-events.DLT}") String batteryDlt) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template,
                (record, exception) -> new TopicPartition(batteryDlt, record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(retryIntervalMs, retryAttempts));
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        return handler;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BatteryEventMessage> batteryKafkaListenerContainerFactory(
            ConsumerFactory<String, BatteryEventMessage> batteryConsumerFactory,
            @Qualifier("batteryKafkaErrorHandler") DefaultErrorHandler batteryKafkaErrorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, BatteryEventMessage> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(batteryConsumerFactory);
        factory.setCommonErrorHandler(batteryKafkaErrorHandler);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }

    @Bean
    public NewTopic batteryEventsTopic(@Value("${gridweaver.kafka.battery-topic:gridweaver-battery-events}") String topic) {
        return new NewTopic(topic, partitions, replicationFactor);
    }

    @Bean
    public NewTopic batteryDeadLetterTopic(@Value("${gridweaver.kafka.battery-dead-letter-topic:gridweaver-battery-events.DLT}") String topic) {
        return new NewTopic(topic, partitions, replicationFactor);
    }

    @Bean
    public NewTopic telemetryEventsTopic() {
        return new NewTopic(telemetryTopic, partitions, replicationFactor);
    }

    @Bean
    public NewTopic telemetryDeadLetterTopic() {
        return new NewTopic(deadLetterTopic, partitions, replicationFactor);
    }
}
