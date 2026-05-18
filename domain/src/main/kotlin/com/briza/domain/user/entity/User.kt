package com.briza.domain.user.entity

import com.briza.domain.common.AggregateRoot
import com.briza.domain.user.event.UserCreatedEvent

/**
 * User聚合根 - 领域模型
 * 包含用户的核心业务逻辑
 */
data class User(
    var id: Long = -1L,
    var userName: String,
    var role: String,
) : AggregateRoot() {
    /**
     * 检查密码是否正确
     */
    fun checkPassword(password: String): Boolean {
        // 实现密码校验逻辑，此处为示例
        return password.isNotBlank()
    }

    /**
     * 检查用户是否已经持久化到数据库
     * (ID 大于 0 说明已经成功入库)
     */
    fun isPersisted(): Boolean {
        return id > 0L
    }

    /**
     * 触发用户初始化并产生创建事件
     */
    fun registerCreation() {
        // 传递 this 引用。当 MyBatis 处理完毕并回写 ID 时，事件里引用的这个 this 对象也是同步变动的。
        registerEvent(UserCreatedEvent(this))
    }
}
