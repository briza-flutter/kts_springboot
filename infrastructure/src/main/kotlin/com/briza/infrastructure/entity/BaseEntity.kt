package com.briza.infrastructure.entity

import org.babyfish.jimmer.sql.GeneratedValue
import org.babyfish.jimmer.sql.GenerationType
import org.babyfish.jimmer.sql.Id
import org.babyfish.jimmer.sql.MappedSuperclass
import java.time.LocalDateTime

/**
 * 基础实体接口 - Jimmer @MappedSuperclass，所有数据库实体的父接口
 */
@MappedSuperclass
interface BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    val createTime: LocalDateTime?

    val updateTime: LocalDateTime?
}
