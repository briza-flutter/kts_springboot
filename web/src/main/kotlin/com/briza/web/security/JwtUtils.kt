package com.briza.web.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

/**
 * JWT 工具类 — 负责 Token 的生成、解析与校验
 */
@Component
class JwtUtils(
    @param:Value($$"${jwt.secret}") private val secret: String,
    @param:Value($$"${jwt.expiration}") private val expiration: Long
) {
    companion object {
        private const val ROLE_CLAIM = "role"
        private const val ROLE_PREFIX = "ROLE_"
    }

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret))
    }

    /**
     * 根据用户名和角色生成 JWT Token
     */
    fun generateToken(username: String, role: String): String {
        val now = Date()
        val expiryDate = Date(now.time + expiration)
        return Jwts.builder()
            .subject(username)
            .claim(ROLE_CLAIM, normalizeRole(role))
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(key)
            .compact()
    }

    /**
     * 从 Token 中提取用户名
     */
    fun getUsernameFromToken(token: String): String {
        return parseClaims(token).subject
    }

    /**
     * 从 Token 中提取角色
     */
    fun getRoleFromToken(token: String): String {
        return normalizeRole(parseClaims(token).get(ROLE_CLAIM, String::class.java) ?: "ROLE_USER")
    }

    /**
     * 校验 Token 是否有效
     */
    fun validateToken(token: String): Boolean {
        return try {
            val claims = parseClaims(token)
            !claims.expiration.before(Date())
        } catch (_: Exception) {
            false
        }
    }

    private fun parseClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    }

    private fun normalizeRole(role: String): String {
        return if (role.startsWith(ROLE_PREFIX)) role else "$ROLE_PREFIX$role"
    }
}
