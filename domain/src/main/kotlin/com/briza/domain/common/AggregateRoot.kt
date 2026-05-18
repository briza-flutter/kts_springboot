package com.briza.domain.common

/**
 * 聚合根基础类，用于管理领域事件
 */
abstract class AggregateRoot {

    @Transient
    private val domainEvents = mutableListOf<Any>()

    protected fun registerEvent(event: Any) {
        domainEvents.add(event)
    }

    fun getDomainEvents(): List<Any> = domainEvents.toList()

    fun clearDomainEvents() {
        domainEvents.clear()
    }
}

