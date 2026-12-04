package com.nexus.pms.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.security.auth.SecurityProtocol;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Production-Ready Kafka Configuration with SASL/SSL Security
 */
@Configuration
@EnableKafka
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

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
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configs.putAll(buildSecurityConfig());
        return new KafkaAdmin(configs);
    }

    /**
     * Producer Factory Configuration with Security
     */
    @Bean
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();

        // Connection
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // Security
        configProps.putAll(buildSecurityConfig());

        // Serialization
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

        // Durability
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");

        // Retry configuration
        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        configProps.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 100);

        // Batching and compression
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        configProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");

        // Timeout configurations
        configProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        configProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);

        // Idempotence
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        configProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);

        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}