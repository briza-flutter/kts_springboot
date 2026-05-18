package com.briza.domain.user.event

import com.briza.domain.user.entity.User

/**
 * 领域事件：用户创建事件
 */
data class UserCreatedEvent(
    val user: User, // 持有 User 聚合实体的引用，不再复制当时的标量属性
    val timestamp: Long = System.currentTimeMillis()
)
