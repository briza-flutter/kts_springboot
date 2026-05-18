package com.briza.common.domain
/**
 * 优雅的值对象创建结果封装
 * 使用 Kotlin 的 sealed interface 和协变 (out) 特性
 */
sealed interface ValueObjectResult<out T, out E> {

    data class Valid<out T>(val value: T) : ValueObjectResult<T, Nothing>

    data class Invalid<out E>(val error: E) : ValueObjectResult<Nothing, E>

    fun valueOrNull(): T? = when (this) {
        is Valid -> value
        is Invalid -> null
    }

    fun failureOrNull(): E? = when (this) {
        is Valid -> null
        is Invalid -> error
    }

    // 提供一个高度函数式的 fold 方法供调用者使用
    fun <R> fold(
        onSuccess: (T) -> R,
        onFailure: (E) -> R
    ): R = when (this) {
        is Valid -> onSuccess(value)
        is Invalid -> onFailure(error)
    }
}
