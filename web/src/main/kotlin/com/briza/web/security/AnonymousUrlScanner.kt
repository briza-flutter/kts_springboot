package com.briza.web.security

import com.briza.web.annotation.Anonymous
import jakarta.servlet.http.HttpServletRequest
import org.springframework.stereotype.Component
import org.springframework.util.AntPathMatcher
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

@Component
class AnonymousUrlScanner(
    private val requestMappingHandlerMapping: RequestMappingHandlerMapping
) {
    // 使用 lazy 确保只有在第一次用到时才去扫描
    val anonymousUrls: Set<String> by lazy {
        val urls = mutableSetOf<String>()
        val handlerMethods = requestMappingHandlerMapping.handlerMethods
        handlerMethods.forEach { (mappingInfo, handlerMethod) ->
            val hasClass = handlerMethod.beanType.isAnnotationPresent(Anonymous::class.java)
            val hasMethod = handlerMethod.hasMethodAnnotation(Anonymous::class.java)
            if (hasClass || hasMethod) {
                urls.addAll(mappingInfo.patternValues)
            }
        }
        urls
    }

    // 检查当前请求是否在白名单中
    fun isAnonymous(request: HttpServletRequest): Boolean {
        val path = request.servletPath
        val matcher = AntPathMatcher()
        return anonymousUrls.any { pattern -> matcher.match(pattern, path) }
    }
}
