package com.briza.infrastructure.cache

import com.briza.domain.cache.CacheService
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class RedisCacheServiceImpl(
    private val redisTemplate: RedisTemplate<String, Any>
) : CacheService {

    companion object {
        private const val KEY_SEPARATOR = "::"
    }

    private fun buildKey(cacheName: String, key: String): String = "$cacheName$KEY_SEPARATOR$key"

    override fun <T> set(cacheName: String, key: String, value: T, timeout: Duration?) {
        val redisKey = buildKey(cacheName, key)
        if (timeout != null) {
            redisTemplate.opsForValue().set(redisKey, value as Any, timeout)
        } else {
            redisTemplate.opsForValue().set(redisKey, value as Any)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> get(cacheName: String, key: String): T? {
        return redisTemplate.opsForValue().get(buildKey(cacheName, key)) as? T
    }

    override fun delete(cacheName: String, key: String): Boolean {
        return redisTemplate.delete(buildKey(cacheName, key)) == true
    }

    override fun hasKey(cacheName: String, key: String): Boolean {
        return redisTemplate.hasKey(buildKey(cacheName, key)) == true
    }
}
