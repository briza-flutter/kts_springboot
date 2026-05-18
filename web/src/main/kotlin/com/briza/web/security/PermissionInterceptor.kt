package com.briza.web.security

import com.briza.common.exception.BusinessException
import com.briza.common.exception.CommonErrorCode
import com.briza.common.exception.ErrorCode
import com.briza.common.log.logger
import com.briza.domain.user.entity.User
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

/**
 * 权限控制拦截器
 * 拦截请求，获取请求的 URL/参数，与当前用户的权限进行比对。
 * 如果没有权限则返回 403 Forbidden。
 */
@Component
class PermissionInterceptor : HandlerInterceptor {

    private val log = logger()

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        // 1. 从 Spring Security 上下文获取当前认证信息
        val authentication = SecurityContextHolder.getContext().authentication

        // 如果用户未经过滤器认证（如白名单公共接口），直接放行
        if (authentication == null || !authentication.isAuthenticated || authentication.principal !is User) {
            return true
        }

        val user = authentication.principal as User
        val requestUri = request.requestURI
        val queryString = request.queryString

        log.info("权限拦截器检查 -> 当前用户: ${user.role}, 请求 URI: ${requestUri}, 请求参数: $queryString")

        // 实际开发中后续解析 Token 的 payload 中的权限集合
        val permission = PermissionHolder.getPermissions()

        // 3. 判断是否具有请求该 url 的权限
        val hasPermission = checkPermission(requestUri, permission, user)

        if (!hasPermission) {
            throw BusinessException(CommonErrorCode.AUTH_ACCESS_DENIED)
        }

        return true // 有权限，放行
    }

    /**
     * 校验权限的模拟逻辑
     */
    private fun checkPermission(requestUri: String, permissions: List<String>, user: User): Boolean {

        // 如果是超级管理员，直接放行 (模拟通过角色判断)
        if (user.role == "ROLE_ADMIN") {
            return true
        }

        // 模拟放行 Swagger 等端点以防拦截过度
        if (requestUri.startsWith("/v3/") || requestUri.startsWith("/swagger-ui") || requestUri.startsWith("/auth/")) {
            return true
        }

        // ==========================================
        // 使用 Spring 强力的路径匹配工具 AntPathMatcher
        // 它可以完美处理带变量的路径如 "/api/users/{id}" 或通配符 "/api/users/**"
        // ==========================================
        val pathMatcher = org.springframework.util.AntPathMatcher()

        // 匹配逻辑：只要当前请求的 URI，能匹配上权限列表里的任意一个定义好的模式即可
        return permissions.any { pattern ->
            pathMatcher.match(pattern, requestUri)
        }
    }
}
