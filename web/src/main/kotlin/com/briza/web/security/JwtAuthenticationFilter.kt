package com.briza.web.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import com.briza.domain.user.entity.User
import com.briza.web.security.PermissionHolder

/**
 * JWT 认证过滤器 — 从请求头中提取并校验 Bearer Token，
 * 校验通过后将用户信息写入 SecurityContext
 */
@Component
class JwtAuthenticationFilter(
    private val jwtUtils: JwtUtils
) : OncePerRequestFilter() {

    companion object {
        private const val AUTHORIZATION_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val token = resolveToken(request)

        if (token != null && jwtUtils.validateToken(token)) {
            val username = jwtUtils.getUsernameFromToken(token)
            val role = jwtUtils.getRoleFromToken(token)

            val user = User(1, username, role)

            // 暂时模拟用户认证，后续对接数据库 UserDetailsService
            val authorities = listOf(SimpleGrantedAuthority(role))
            val authentication = UsernamePasswordAuthenticationToken(user, null, authorities)
            authentication.details = WebAuthenticationDetailsSource().buildDetails(request)

            SecurityContextHolder.getContext().authentication = authentication
            PermissionHolder.setPermissions(listOf("/api/user/{id}"))
        }

        filterChain.doFilter(request, response)
    }

    /**
     * 从 Authorization 头中提取 Bearer Token
     */
    private fun resolveToken(request: HttpServletRequest): String? {
        val bearerToken = request.getHeader(AUTHORIZATION_HEADER)
        return if (!bearerToken.isNullOrBlank() && bearerToken.startsWith(BEARER_PREFIX)) {
            bearerToken.substring(BEARER_PREFIX.length)
        } else {
            null
        }
    }
}
