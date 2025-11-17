package com.bidhan.SpringBootIntializer.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;


@Configuration
@EnableCaching
public class RedisConfig {
    @Autowired
    private RedisProperties redisProperties;

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration(
                redisProperties.getHost(),
                redisProperties.getPort()
        );
        if(redisProperties.getPassword() != null) {
            redisStandaloneConfiguration.setPassword(redisProperties.getPassword());
        }

        /* This creates a connection of pools so everytime new redis connection doesnt need to be created and we can reuse the created connections
        // We are keeping max 10 connection idle to be ready when there is a peak in traffic
        // Minimum connection will be 5, so redis doesn't shrink to zero when traffic comes down
        // Max connections will be 20 at anytime to use.
        GenericObjectPoolConfig<?> poolConfig = new GenericObjectPoolConfig<>();
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(5);
        poolConfig.setMaxTotal(20);
         */

        // Creates a timeout that redis connection will wait for max 5 seconds in case of network problem
        // If redis doesn't respond in 5 seconds , fail that operation
        // 2
        // before shutting down redis will give 100 mls to close things gracefully, after that force close.
        // Without this spring might take 5-10 seconds every time to shut down
        // Redis is slow to suspending shutdown.
        LettuceClientConfiguration lettuceClientConfiguration = LettuceClientConfiguration.builder()
                .commandTimeout(Duration.ofSeconds(5))
                .shutdownTimeout(Duration.ofMillis(100))
                .build();
        return new LettuceConnectionFactory(redisStandaloneConfiguration,lettuceClientConfiguration);
    }

    // Redis template is used to connect sprint boot app to redis server
    // Redis template talk to redis
    @Bean
    public RedisTemplate<String, Object> redisTemplate(LettuceConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Tells RedisTemplate to store keys as plain readable strings, not Java objects.
        // Without this \xAC\xED\x00\x05t\x00\x06Person:1   (unreadable)
        // "Person:1"
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer();

        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        // Instantiate the template
        template.afterPropertiesSet();
        return template;
    }

    // When using @Cacheable, store cached values in Redis using JSON format, readable keys, and with custom TTLs for each cache.”
    // CacheManager is core object that handles cacheable, cache-put, cache-evict
    // This tells Redis to store all values as JSON in cache not binary which is default and hard to debug
    // Sets TTL for all cache
    // Disable caching null values
    @Bean
    public CacheManager cacheManager(LettuceConnectionFactory factory) {

        // Base configuration for all caches
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer())
                )
                .entryTtl(Duration.ofMinutes(10))     // default TTL = 10 mins
                .disableCachingNullValues();

        // Per-cache custom TTLs
        // Customise different TTL for different purposes.
        Map<String, RedisCacheConfiguration> cacheConfigs = Map.of(
                "shortCache", defaultConfig.entryTtl(Duration.ofMinutes(1)),
                "longCache",  defaultConfig.entryTtl(Duration.ofHours(2))
        );

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

}
