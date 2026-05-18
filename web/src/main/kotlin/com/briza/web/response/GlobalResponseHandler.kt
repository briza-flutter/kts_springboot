package com.briza.web.response

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.RestControllerAdvice

import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice
import tools.jackson.databind.ObjectMapper

@RestControllerAdvice(basePackages = ["com.briza.ruoyi.web.controller"])
class GlobalResponseHandler(private val objectMapper: ObjectMapper) : ResponseBodyAdvice<Any> {
    override fun supports(
        returnType: org.springframework.core.MethodParameter,
        converterType: Class<out org.springframework.http.converter.HttpMessageConverter<*>>
    ): Boolean {
        return true
    }

    override fun beforeBodyWrite(
        body: Any?,
        returnType: org.springframework.core.MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out org.springframework.http.converter.HttpMessageConverter<*>>,
        request: org.springframework.http.server.ServerHttpRequest,
        response: org.springframework.http.server.ServerHttpResponse
    ): Any {
        // 如果已经是 AjaxResult 类型，则直接返回
        if (body is AjaxResult<*>) {
            return body
        }
        val ajaxResult = AjaxResult.success(body)

        // 如果返回值是 String，Spring 会默认使用 StringHttpMessageConverter
        // 此时如果直接返回 AjaxResult 对象，就会报类型转换异常（无法将对象 cast 为 String）
        // 解决方案是如果是 String 类型，我们要主动转成 JSON 字符串返回
        if (returnType.parameterType == String::class.java) {
            response.headers.contentType = MediaType.APPLICATION_JSON
            return objectMapper.writeValueAsString(ajaxResult)
        }

        // 其余情况直接返回包装对象，Spring 的 JacksonConverter 会负责处理它
        return ajaxResult

    }

}
