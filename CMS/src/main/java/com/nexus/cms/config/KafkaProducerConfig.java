package com.nexus.cms.config;

import com.nexus.cms.util.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.security.auth.SecurityProtocol;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka producer configuration.
 * <p>
 * Kept apart from {@link KafkaConfig} so that the dead letter recoverer in
 * {@link KafkaErrorHandlingConfig} can depend on the {@link KafkaTemplate}
 * without creating a circular bean dependency:
 * <pre>
 * KafkaConfig -&gt; CommonErrorHandler -&gt; DeadLetterPublishingRecoverer -&gt; KafkaTemplate
 * KafkaTemplate -&gt; KafkaProducerConfig (this class)
 * </pre>
 * <p>
 * <b>Serialisation</b><br>
 * Keys and values are plain strings. Payloads are serialised to JSON by the
 * producer before publishing, so the broker carries a self-describing document
 * and a consumer can evolve its own model without a coordinated rollout.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerConfig {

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

    /**
     * Producer Factory Configuration with Security
     * Configures high-reliability producer with exactly-once semantics
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();

        // Connection
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, webConstants.getBootstrapServers());

        // Security
        configProps.putAll(buildSecurityConfig());

        // Serialization
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

        // Durability - Requires all replicas to acknowledge
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");

        // Retry configuration
        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        configProps.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 100);

        // Batching and compression for throughput
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");

        // Timeout configurations
        configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);

        // Idempotence - Ensures exactly-once semantics without transactions
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        configProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);

        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
