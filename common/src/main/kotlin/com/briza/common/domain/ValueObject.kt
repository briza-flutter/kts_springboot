package com.briza.common.domain

abstract class ValueObject<T> {

    abstract val value: T

    override fun equals(other: Any?): Boolean {
        if (this === other) return true // 引用相等，是否为同一个内存地址对象
        if (other == null || this::class != other::class) return false

        other as ValueObject<*>

        return value == other.value // 结构/值相等，底层调用 equals()
    }

    override fun hashCode(): Int {
        return value?.hashCode() ?: 0
    }
}
