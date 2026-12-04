package com.nexus.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.core.event.OutboxRelayService;
import com.nexus.core.event.outbox.EventOutboxRepo;
import com.nexus.core.event.transport.EventTransport;
import com.nexus.core.event.transport.KafkaEventTransport;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.security.auth.SecurityProtocol;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka producer configuration for the event subsystem with SASL/SSL Security.
 * <p>
 * Core is a producer only: it publishes domain events to Kafka for the CMS
 * consumer to project. It has no listeners and no broker configuration of
 * its own beyond the producer.
 */
@Configuration
public class CoreKafkaProducerConfig {

    /**
     * SASL/SSL Security Configuration
     */
    @Value("${spring.kafka.security.protocol:SASL_SSL}")
    private String securityProtocol;

    @Value("${spring.kafka.sasl.mechanism:SCRAM-SHA-512}")
    private String saslMechanism;

    @Value("${spring.kafka.sasl.jaas.config:}")
    private String saslJaasConfig;

    @Value("${spring.kafka.ssl.truststore.location:}")
    private String sslTruststoreLocation;

    @Value("${spring.kafka.ssl.truststore.password:}")
    private String sslTruststorePassword;

    @Value("${spring.kafka.ssl.keystore.location:}")
    private String sslKeystoreLocation;

    @Value("${spring.kafka.ssl.keystore.password:}")
    private String sslKeystorePassword;

    @Value("${spring.kafka.ssl.key.password:}")
    private String sslKeyPassword;

    @Bean
    public TransactionTemplate transactionTemplate(
            PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    /**
     * Builds common SASL/SSL security configuration map for producer.
     */
    private Map<String, Object> buildSecurityConfig() {
        Map<String, Object> configs = new HashMap<>();

        // Security Protocol
        configs.put("security.protocol", securityProtocol);
        configs.put("sasl.mechanism", saslMechanism);

        // JAAS Configuration for SASL
        if (saslJaasConfig != null && !saslJaasConfig.isBlank()) {
            configs.put("sasl.jaas.config", saslJaasConfig);
        }

        // SSL Configuration
        if (SecurityProtocol.SSL.name().equals(securityProtocol) ||
                SecurityProtocol.SASL_SSL.name().equals(securityProtocol)) {

            if (sslTruststoreLocation != null && !sslTruststoreLocation.isBlank()) {
                configs.put("ssl.truststore.location", sslTruststoreLocation);
            }
            if (sslTruststorePassword != null && !sslTruststorePassword.isBlank()) {
                configs.put("ssl.truststore.password", sslTruststorePassword);
            }
            if (sslKeystoreLocation != null && !sslKeystoreLocation.isBlank()) {
                configs.put("ssl.keystore.location", sslKeystoreLocation);
            }
            if (sslKeystorePassword != null && !sslKeystorePassword.isBlank()) {
                configs.put("ssl.keystore.password", sslKeystorePassword);
            }
            if (sslKeyPassword != null && !sslKeyPassword.isBlank()) {
                configs.put("ssl.key.password", sslKeyPassword);
            }

            // SSL Endpoint verification
            configs.put("ssl.endpoint.identification.algorithm", "https");
        }

        return configs;
    }

    @Bean
    public ProducerFactory<String, Object> coreProducerFactory(Environment env) {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                env.getProperty("spring.kafka.bootstrap-servers", "localhost:9092"));
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");
        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        configProps.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 100);
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
        configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        configProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);

        // Security
        configProps.putAll(buildSecurityConfig());

        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> coreProducerFactory) {
        return new KafkaTemplate<>(coreProducerFactory);
    }

    @Bean
    public EventTransport eventTransport(KafkaTemplate<String, Object> kafkaTemplate,
                                         ObjectMapper objectMapper) {
        return new KafkaEventTransport(kafkaTemplate, objectMapper);
    }

    /**
     * The outbox relay. Runs on a fixed delay, publishes the pending rows in
     * batches, re-arms the failed ones, and purges the expired ones.
     */
    @Bean
    public OutboxRelayService outboxRelayService(EventOutboxRepo outboxRepo,
                                                 EventTransport eventTransport,
                                                 TransactionTemplate transactionTemplate,
                                                 @Value("${outbox.relay.enabled:true}") boolean relayEnabled,
                                                 @Value("${outbox.relay.max-attempts:10}") int maxAttempts,
                                                 @Value("${outbox.relay.batch-size:100}") int batchSize,
                                                 @Value("${outbox.failed-retention.days:30}") int failedRetentionDays,
                                                 @Value("${outbox.replay.enabled:true}") boolean replayEnabled,
                                                 @Value("${outbox.replay.max-replays:3}") int maxReplays,
                                                 @Value("${outbox.replay.cooldown-seconds:60}") long cooldownSeconds) {
        return new OutboxRelayService(outboxRepo, eventTransport, transactionTemplate, relayEnabled, maxAttempts, batchSize, failedRetentionDays,
                replayEnabled, maxReplays, cooldownSeconds);
    }
}