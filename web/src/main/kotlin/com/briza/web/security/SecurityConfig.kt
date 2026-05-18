package com.briza.web.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Spring Security 核心配置
 * - 禁用 CSRF（无状态 API）
 * - Session 设置为 STATELESS
 * - 公共端点白名单放行
 * - 其余接口均需认证
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val jwtAuthenticationEntryPoint: JwtAuthenticationEntryPoint,
    private val jwtAccessDeniedHandler: JwtAccessDeniedHandler,
    private val scanner: AnonymousUrlScanner
) {

    /**
     * 公共端点白名单 — 无需 JWT 认证即可访问
     */
    private val publicEndpoints = arrayOf(
        "/auth/login",
        // Swagger / OpenAPI
        "/v3/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html",
        // Spring Boot Actuator (optional)
        "/actuator/**",
        "/druid/**"
    )

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .requestCache { it.disable() }
            .exceptionHandling {
                it.authenticationEntryPoint(jwtAuthenticationEntryPoint)
                it.accessDeniedHandler(jwtAccessDeniedHandler)
            }
            .authorizeHttpRequests {
                it.requestMatchers(*publicEndpoints).permitAll()
                //it.anyRequest().authenticated()
                it.anyRequest().access { authentication, objectContext ->
                    val request = objectContext.request
                    // 检查当前请求路径对应的 Handler 是否有 @Anonymous 注解
                    val isAnonymous = scanner.isAnonymous(request)

                    // 2. 检查是否是真正登录的用户（排除匿名对象）
                    val auth = authentication.get()
                    val isRealAuthenticated = auth.isAuthenticated && auth !is AnonymousAuthenticationToken

                    AuthorizationDecision(isAnonymous || isRealAuthenticated)
                }
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager {
        return config.authenticationManager
    }
}
