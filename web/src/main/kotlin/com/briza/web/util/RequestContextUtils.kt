package com.briza.web.util

import org.springframework.web.context.request.RequestAttributes
import org.springframework.web.context.request.RequestContextHolder

/**
 * 请求上下文工具类，用于在同一个 HTTP 请求的生命周期内共享数据。
 * 基于 Spring 原生的 RequestContextHolder，请求结束后会自动销毁，不存在内存泄漏风险。
 */
object RequestContextUtils {

    /**
     * 在当前请求中存放任意数据
     */
    fun set(key: String, value: Any) {
        val requestAttributes = RequestContextHolder.getRequestAttributes()
        requestAttributes?.setAttribute(key, value, RequestAttributes.SCOPE_REQUEST)
    }

    /**
     * 从当前请求中获取对应数据
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): T? {
        val requestAttributes = RequestContextHolder.getRequestAttributes()
        return requestAttributes?.getAttribute(key, RequestAttributes.SCOPE_REQUEST) as? T
    }

    /**
     * 移除数据
     */
    fun remove(key: String) {
        val requestAttributes = RequestContextHolder.getRequestAttributes()
        requestAttributes?.removeAttribute(key, RequestAttributes.SCOPE_REQUEST)
    }
}