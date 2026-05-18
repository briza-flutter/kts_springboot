package com.briza.domain.cache

import java.time.Duration

/**
 * Cache abstraction for Domain layer (DDD port).
 * Used to hide the infrastructure implementation (e.g., Redis).
 */
interface CacheService {

    /**
     * Default cache namespace used by legacy single-key methods.
     */
    companion object {
        const val DEFAULT_CACHE_NAME = "default"
    }

    /**
     * Store a value in the cache with an optional timeout.
     */
    fun <T> set(cacheName: String, key: String, value: T, timeout: Duration? = null)

    /**
     * Store a value in the default cache namespace.
     */
    fun <T> set(key: String, value: T, timeout: Duration? = null) {
        set(DEFAULT_CACHE_NAME, key, value, timeout)
    }

    /**
     * Retrieve a value from the cache.
     */
    fun <T> get(cacheName: String, key: String): T?

    /**
     * Retrieve a value from the default cache namespace.
     */
    fun <T> get(key: String): T? = get(DEFAULT_CACHE_NAME, key)

    /**
     * Delete a value from the cache.
     */
    fun delete(cacheName: String, key: String): Boolean

    /**
     * Delete a value from the default cache namespace.
     */
    fun delete(key: String): Boolean = delete(DEFAULT_CACHE_NAME, key)

    /**
     * Check if a key exists in the cache.
     */
    fun hasKey(cacheName: String, key: String): Boolean

    /**
     * Check if a value exists in the default cache namespace.
     */
    fun hasKey(key: String): Boolean = hasKey(DEFAULT_CACHE_NAME, key)

}
