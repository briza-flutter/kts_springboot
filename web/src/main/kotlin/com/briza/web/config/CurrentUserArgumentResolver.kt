package com.briza.web.config

import com.briza.common.log.logger
import com.briza.domain.user.entity.User
import com.briza.web.annotation.CurrentUser
import org.springframework.core.MethodParameter
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer


@Component
class CurrentUserArgumentResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.hasParameterAnnotation(CurrentUser::class.java) &&
                parameter.parameterType == User::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any? {
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication != null && authentication.principal is User) {
            return authentication.principal as User
        }

        val currentUserAnnotation = parameter.getParameterAnnotation(CurrentUser::class.java)
        val isRequired = currentUserAnnotation?.required ?: true

        if (isRequired) {
            logger().error("当前请求未认证，无法获取用户信息。如遇白名单接口，请设置 @CurrentUser(required = false)")
            throw org.springframework.security.authentication.AuthenticationCredentialsNotFoundException("401 Unauthorized: 当前请求未认证，无法获取用户信息")

        }
        return null
    }
}
