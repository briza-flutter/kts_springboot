package com.briza.web.config

import com.briza.web.response.AjaxResult
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.core.converter.ModelConverters
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springdoc.core.customizers.GlobalOpenApiCustomizer
import org.springdoc.core.customizers.GlobalOperationCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.lang.reflect.ParameterizedType

@Configuration
class OpenApiConfig {

    private val referencedTypes = mutableSetOf<Class<*>>()
    /**
     * Swagger 鉴权配置：在 UI 中启用 Bearer Token 输入框。
     */
    @Bean
    fun openApiWithJwtSecurity(): OpenAPI {
        val schemeName = "bearerAuth"
        return OpenAPI()
            .components(
                Components().addSecuritySchemes(
                    schemeName,
                    SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                )
            )
            .addSecurityItem(SecurityRequirement().addList(schemeName))
    }

    /**
     * 全局 Operation 定制器，处理两种情况：
     * 1. 返回非 AjaxResult 的接口 → 包装为 AjaxResult schema（与 GlobalResponseHandler 运行时行为一致）
     * 2. 返回 AjaxResult<T> 的接口 → 重建 schema 让 data 字段正确 $ref 引用 T
     */
    @Bean
    fun ajaxResultOperationCustomizer(): GlobalOperationCustomizer {
        return GlobalOperationCustomizer { operation, handlerMethod ->
            val responses = operation.responses ?: return@GlobalOperationCustomizer operation
            val successResponse = responses["200"] ?: return@GlobalOperationCustomizer operation

            val returnType = handlerMethod.returnType
            val isAlreadyAjaxResult = AjaxResult::class.java.isAssignableFrom(returnType.parameterType)

            if (isAlreadyAjaxResult) {
                // 显式返回 AjaxResult<T> — 修复 data 字段的泛型引用
                fixAjaxResultSchema(successResponse, returnType)
            } else {
                // 未包装 — 用 AjaxResult 包装
                wrapResponseInAjaxResult(successResponse)
            }

            operation
        }
    }

    /**
     * 全局 Schema 清理：移除 SpringDoc 自动生成的 "AjaxResultXxx" 冗余 schema，
     * 保留 AjaxResultObject（错误响应使用）。
     */
    @Bean
    fun cleanupSchemaCustomizer(): GlobalOpenApiCustomizer {
        return GlobalOpenApiCustomizer { openApi ->
            val schemas = openApi.components?.schemas ?: return@GlobalOpenApiCustomizer
            // 保留 AjaxResultObject，它用于错误响应（400/500）
            val toRemove = schemas.keys.filter {
                it.startsWith("AjaxResult") && it != "AjaxResult" && it != "AjaxResultObject"
            }
            toRemove.forEach { schemas.remove(it) }

            // 补注册：fixAjaxResultSchema 中通过 $ref 引用的 DTO 可能未被 SpringDoc 自动注册到 components/schemas
            val modelConverters = ModelConverters.getInstance()
            for (clazz in referencedTypes) {
                val name = clazz.simpleName
                if (!schemas.containsKey(name)) {
                    val resolved = modelConverters.readAll(clazz)
                    schemas.putAll(resolved)
                }
            }
        }
    }

    /**
     * 处理显式返回 AjaxResult<T> 的情况：
     * 通过反射获取泛型参数 T 的类名，重建 schema 使 data 字段通过 $ref 引用 T。
     */
    private fun fixAjaxResultSchema(
        successResponse: ApiResponse,
        returnType: org.springframework.core.MethodParameter
    ) {
        val genericType = returnType.genericParameterType
        if (genericType !is ParameterizedType) return

        val typeArgs = genericType.actualTypeArguments
        if (typeArgs.isEmpty()) return

        val innerType = typeArgs[0]
        val innerTypeName = when (innerType) {
            is Class<*> -> innerType.simpleName
            is ParameterizedType -> (innerType.rawType as? Class<*>)?.simpleName
            else -> null
        } ?: return

        // 构建带正确 $ref 的 data 字段
        val dataSchema = when (innerType) {
            is Class<*> -> {
                referencedTypes.add(innerType)
                Schema<Any>().`$ref`("#/components/schemas/$innerTypeName")
            }
            is ParameterizedType -> {
                // 例如 AjaxResult<List<String>> → data 是 array
                val rawClass = innerType.rawType as? Class<*>
                if (rawClass != null && List::class.java.isAssignableFrom(rawClass)) {
                    val itemType = innerType.actualTypeArguments.firstOrNull()
                    val itemSchema = if (itemType is Class<*>) {
                        mapPrimitiveType(itemType) ?: run {
                            referencedTypes.add(itemType)
                            Schema<Any>().`$ref`("#/components/schemas/${itemType.simpleName}")
                        }
                    } else {
                        Schema<Any>().type("object")
                    }
                    Schema<Any>().type("array").items(itemSchema)
                } else {
                    if (rawClass != null) referencedTypes.add(rawClass)
                    Schema<Any>().`$ref`("#/components/schemas/$innerTypeName")
                }
            }

            else -> Schema<Any>().type("object")
        }

        val wrapperSchema = buildAjaxResultSchema(dataSchema)
        applySchemaToResponse(successResponse, wrapperSchema)
    }

    /**
     * 处理返回非 AjaxResult 的情况：
     * 将原始 response schema 包装到 AjaxResult 的 data 字段中。
     */
    private fun wrapResponseInAjaxResult(successResponse: ApiResponse) {
        val content = successResponse.content
        val mediaType = content?.get("application/json") ?: content?.get("*/*")
        val originalSchema = mediaType?.schema

        val dataSchema = originalSchema ?: Schema<Any>().type("object")
        val wrapperSchema = buildAjaxResultSchema(dataSchema)
        applySchemaToResponse(successResponse, wrapperSchema)
    }

    /**
     * 构建 AjaxResult 的 schema 结构：{ code, msg, data }
     * 如果 data 使用了 $ref，则用 allOf 包装以便 Swagger UI 正确显示引用类型名
     */
    private fun buildAjaxResultSchema(dataSchema: Schema<*>): Schema<Any> {
        // 如果 data 是 $ref 引用，用 allOf 包装，让 Swagger UI 显示可点击的类型名
        val wrappedDataSchema = if (dataSchema.`$ref` != null) {
            Schema<Any>().apply {
                description = "业务数据"
                allOf = listOf(dataSchema)
            }
        } else {
            dataSchema.description("业务数据")
        }

        return Schema<Any>().apply {
            type = "object"
            description = "统一响应格式"
            addProperty("code", Schema<Int>().type("integer").example(200).description("状态码"))
            addProperty("msg", Schema<String>().type("string").example("Success").description("提示消息"))
            addProperty("data", wrappedDataSchema)
        }
    }

    /**
     * 将 schema 应用到 response，并统一 content-type 为 application/json
     */
    private fun applySchemaToResponse(successResponse: ApiResponse, schema: Schema<*>) {
        val content = successResponse.content ?: Content().also { successResponse.content = it }
        val mediaType = content["application/json"] ?: content["*/*"] ?: MediaType()

        mediaType.schema = schema

        content.remove("*/*")
        content.addMediaType("application/json", mediaType)
    }

    /**
     * 将 Java 基础类型映射为 OpenAPI schema
     */
    private fun mapPrimitiveType(clazz: Class<*>): Schema<*>? {
        return when (clazz) {
            String::class.java -> Schema<String>().type("string")
            Int::class.java -> Schema<Int>().type("integer").format("int32")
            Long::class.java -> Schema<Long>().type("integer").format("int64")
            Double::class.java -> Schema<Double>().type("number").format("double")
            Float::class.java -> Schema<Float>().type("number").format("float")
            Boolean::class.java -> Schema<Boolean>().type("boolean")
            else -> null
        }
    }
}
