package com.briza.common.log
/**
 * 领域/应用层可用的日志防腐层接口，隔离底层具体日志框架。
 */
interface AppLogger {
    fun trace(msg: String)
    fun debug(msg: String)
    fun info(msg: String)
    fun warn(msg: String)
    fun error(msg: String)
    fun error(msg: String, t: Throwable)
}

