package com.nexus.cms.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.nexus.cms.chat.config.RedisMessageSubscriber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

import java.time.Duration;

/**
 * Redis Configuration for Chat System with SSL/TLS and Password Authentication
 *
 * <p>Uses Redis for:
 * 1. Session storage - distributes WebSocket sessions across nodes
 * 2. Presence tracking - tracks online users with TTL
 * 3. Temporary data - typing indicators, read receipts cache (optional)
 * 4. Pub/Sub messaging for real-time chat
 *
 * <p>Prerequisites:
 * - Redis server running (configured in application.properties)
 * - spring-boot-starter-data-redis dependency
 * - Redis server with TLS/SSL enabled (recommended for production)
 * - Redis ACL or password authentication (recommended for production)
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800) // 30 minutes session timeout
@Slf4j
public class RedisConfig {

    /** Redis connection configuration from properties */
    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Value("${spring.redis.password:}")
    private String redisPassword;

    @Value("${spring.redis.ssl.enabled:false}")
    private boolean sslEnabled;

    @Value("${spring.redis.timeout:30000}")
    private int connectionTimeoutMs;

    @Value("${spring.redis.lettuce.pool.max-active:8}")
    private int poolMaxActive;

    @Value("${spring.redis.lettuce.pool.max-idle:8}")
    private int poolMaxIdle;

    @Value("${spring.redis.lettuce.pool.min-idle:0}")
    private int poolMinIdle;

    /**
     * Creates LettuceConnectionFactory with SSL and password authentication.
     * This is the primary connection factory for all Redis operations.
     */
    @Bean
    public LettuceConnectionFactory lettuceConnectionFactory() {
        RedisStandaloneConfiguration serverConfig = new RedisStandaloneConfiguration();
        serverConfig.setHostName(redisHost);
        serverConfig.setPort(redisPort);

        if (redisPassword != null && !redisPassword.isBlank()) {
            serverConfig.setPassword(redisPassword);
        }

        LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder()
                .commandTimeout(Duration.ofMillis(connectionTimeoutMs))
                .shutdownTimeout(Duration.ofSeconds(10));

        // Configure SSL/TLS if enabled
        if (sslEnabled) {
            builder.useSsl();
        }

        return new LettuceConnectionFactory(serverConfig, builder.build());
    }

    /**
     * Configure RedisTemplate for storing objects in Redis
     * Uses JSON serialization for complex objects with proper type handling
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Use StringRedisSerializer for keys
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // Use default Jackson serializer (no polymorphic default typing)
        JacksonJsonRedisSerializer<Object> jacksonSerializer = new JacksonJsonRedisSerializer<>(Object.class);

        // Set key-value serializers
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(jacksonSerializer);

        // Set hash field-value serializers
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(jacksonSerializer);

        // Enable transaction support
        template.setEnableTransactionSupport(true);

        template.afterPropertiesSet();
        return template;
    }

    // for Pub/Sub
    @Bean
    public RedisMessageListenerContainer redisListenerContainer(
            RedisConnectionFactory factory,
            RedisMessageSubscriber subscriber) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        container.addMessageListener(subscriber,
                new PatternTopic("conversation:*")); // listen to all conversation channels
        return container;
    }

    /**
     * Alternative: StringRedisTemplate for simple string operations
     * Useful for presence tracking, counters, cache flags
     * Auto-configured by Spring Boot, available for injection
     */
    // @Bean
    // public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
    //     return new StringRedisTemplate(factory);
    // }
}