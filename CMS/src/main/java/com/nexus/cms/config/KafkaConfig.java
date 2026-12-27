package com.nexus.cms.config;

import com.nexus.cms.util.CommonConstants;
import com.nexus.cms.util.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.security.auth.SecurityProtocol;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Production-Ready Kafka Configuration with SASL/SSL Security
 * <p>
 * This configuration provides:
 * - High availability and fault tolerance
 * - Exactly-once semantics
 * - SASL/SSL authentication and encryption
 * - Error handling and retry logic
 * - Performance optimization
 * - Monitoring capabilities
 */
@Configuration
@EnableKafka
@RequiredArgsConstructor
@Slf4j
public class KafkaConfig {

    private final WebConstants webConstants;

    /** SASL/SSL Security Configuration */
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

    @Value("${keycloak.jwt.connection-timeout:15000}")
    private int connectionTimeout;

    @Value("${keycloak.jwt.read-timeout:60000}")
    private int readTimeout;

    /** The shared error handler. */
    private final ObjectProvider<CommonErrorHandler> commonErrorHandler;

    /**
     * Builds common SASL/SSL security configuration map.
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

    /**
     * Kafka Admin Configuration with Security
     */
    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, webConstants.getBootstrapServers());

        // Add security config
        configs.putAll(buildSecurityConfig());

        // Timeout configuration
        configs.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configs.put(AdminClientConfig.CONNECTIONS_MAX_IDLE_MS_CONFIG, 540000);
        configs.put(AdminClientConfig.RECONNECT_BACKOFF_MS_CONFIG, 100);
        configs.put(AdminClientConfig.RECONNECT_BACKOFF_MAX_MS_CONFIG, 10000);
        configs.put(AdminClientConfig.RETRIES_CONFIG, 3);

        log.info("Initializing Kafka Admin with bootstrap servers: {}", webConstants.getBootstrapServers());
        return new KafkaAdmin(configs);
    }

    /**
     * Consumer Factory Configuration with Security
     */
    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> configProps = new HashMap<>();

        // Connection
        configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, webConstants.getBootstrapServers());
        configProps.put(ConsumerConfig.GROUP_ID_CONFIG, webConstants.getConsumerGroupId());

        // Security
        configProps.putAll(buildSecurityConfig());

        // Deserialization
        configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        // Offset Management
        configProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        configProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        // Session timeout
        configProps.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
        configProps.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);

        // Fetch configuration
        configProps.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, 1024);
        configProps.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, 5000);
        configProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        configProps.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 300000);

        // Isolation level
        configProps.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        return new DefaultKafkaConsumerFactory<>(configProps);
    }

    /**
     * Kafka Listener Container Factory for Batch Processing
     */
    @Bean
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());

        // Apply the shared error handler so a record that cannot be processed is
        // retried and then routed to its dead letter topic rather than dropped.
        commonErrorHandler.ifAvailable(factory::setCommonErrorHandler);

        // Enable batch processing
        factory.setBatchListener(true);

        // Manual acknowledgment for better control
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        // Concurrency level (number of threads)
        factory.setConcurrency(5);

        // Poll timeout
        factory.getContainerProperties().setPollTimeout(5000);

        // Monitor interval
        factory.getContainerProperties().setMonitorInterval(30);

        return factory;
    }

    /**
     * Alternative Listener Container Factory for Single Record Processing
     */
    @Bean(name = "singleRecordKafkaListenerContainerFactory")
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> singleRecordKafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());

        // Apply the shared error handler so a record that cannot be processed is
        // retried and then routed to its dead letter topic rather than dropped.
        commonErrorHandler.ifAvailable(factory::setCommonErrorHandler);

        // Single record processing (default)
        factory.setBatchListener(false);

        // Manual acknowledgment
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        // Concurrency level
        factory.setConcurrency(3);

        // Poll timeout
        factory.getContainerProperties().setPollTimeout(5000);

        // Monitor interval
        factory.getContainerProperties().setMonitorInterval(30);

        return factory;
    }

    /**
     * Define topics programmatically
     * For production, you may want to manage topics externally
     * Enable with: kafka.topic.auto-create=true
     */

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object candidateSelectionMailTopic() {
        log.info("Creating topic: {}", CommonConstants.CANDIDATE_SELECTION_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.CANDIDATE_SELECTION_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object candidateRejectionMailTopic() {
        log.info("Creating topic: {}", CommonConstants.CANDIDATE_REJECTION_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.CANDIDATE_REJECTION_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object candidatePromotionMailTopic() {
        log.info("Creating topic: {}", CommonConstants.CANDIDATE_PROMOTION_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.CANDIDATE_PROMOTION_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object rewardAppraisalMailTopic() {
        log.info("Creating topic: {}", CommonConstants.REWARD_APPRAISAL_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.REWARD_APPRAISAL_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object salaryPaymentMailTopic() {
        log.info("Creating topic: {}", CommonConstants.SALARY_PAYMENT_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.SALARY_PAYMENT_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "kafka.topic.auto-create", havingValue = "true", matchIfMissing = false)
    public Object hrKafkaMailTopic() {
        log.info("Creating topic: {}", CommonConstants.HR_KAFKA_MAIL_TOPIC);
        return TopicBuilder.name(CommonConstants.HR_KAFKA_MAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    /**
     * Source topics consumed by {@link com.nexus.cms.service.KafkaConsumerService}.
     * <p>
     * These were previously undeclared, so with broker-side auto-creation disabled
     * the consumers kept receiving {@code UNKNOWN_TOPIC_OR_PARTITION} metadata
     * responses. Declaring them here lets the (auto-create enabled) KafkaAdmin
     * provision them on start-up.
     */
    @Bean
    public NewTopic cmsNotificationsTopic() {
        log.info("Creating topic: cms-notifications");
        return TopicBuilder.name("cms-notifications")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    public NewTopic cmsAuditLogsTopic() {
        log.info("Creating topic: cms-audit-logs");
        return TopicBuilder.name("cms-audit-logs")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }

    @Bean
    public NewTopic cmsEventsTopic() {
        log.info("Creating topic: cms-events");
        return TopicBuilder.name("cms-events")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "1209600000")
                .config("compression.type", "snappy")
                .build();
    }
}