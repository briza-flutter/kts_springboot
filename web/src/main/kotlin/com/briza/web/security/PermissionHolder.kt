package com.briza.web.security

import org.springframework.web.context.request.RequestAttributes
import org.springframework.web.context.request.RequestContextHolder

class PermissionHolder {
    companion object {
        private const val KEY = "permissions"

        /// 在request 设置当前的权限 ，用servlet context
        fun setPermissions(permissions: List<String>) {
            RequestContextHolder.currentRequestAttributes()
                .setAttribute(KEY, permissions, RequestAttributes.SCOPE_REQUEST)
        }

        fun getPermissions(): List<String> {
            val v = RequestContextHolder.currentRequestAttributes()
                .getAttribute(KEY, RequestAttributes.SCOPE_REQUEST)
            return (v as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        }
    }

}