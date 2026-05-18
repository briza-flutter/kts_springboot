package com.briza.common.log
/**
 * 领域/应用层可用的日志工厂接口，提供依赖注入切入点。
 */
interface AppLoggerFactory {
    fun getLogger(clazz: Class<*>): AppLogger
}

