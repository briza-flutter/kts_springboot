package com.briza.ruoyi.infrastructure.cache

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.RedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
import java.time.Duration

@Configuration
class RedisConfig {

    @Bean
    fun redisCacheConfiguration(): RedisCacheConfiguration {
        val keySerializer = RedisSerializer.string()
        val valueSerializer = RedisSerializer.json()

        return RedisCacheConfiguration.defaultCacheConfig()
            .serializeKeysWith(SerializationPair.fromSerializer(keySerializer))
            .serializeValuesWith(SerializationPair.fromSerializer(valueSerializer))
            .entryTtl(Duration.ofHours(1))
    }

    @Bean
    fun redisCacheManager(
        connectionFactory: RedisConnectionFactory,
        redisCacheConfiguration: RedisCacheConfiguration
    ): RedisCacheManager {
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(redisCacheConfiguration)
            .transactionAware()
            .build()
    }

    @Bean
    fun redisTemplate(connectionFactory: RedisConnectionFactory): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = connectionFactory

        // Key uses String serialization
        template.keySerializer = RedisSerializer.string()
        template.hashKeySerializer = RedisSerializer.string()

        // Spring Data Redis 4 recommended JSON serializer entrypoint.
        val jsonSerializer = RedisSerializer.json()
        template.valueSerializer = jsonSerializer
        template.hashValueSerializer = jsonSerializer

        template.afterPropertiesSet()
        return template
    }
}
