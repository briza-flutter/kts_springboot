package com.briza.infrastructure.log

import com.briza.common.log.AppLogger
import org.slf4j.Logger

/**
 * 基础设施层对于领域防腐层日志接口的实现。
 */
class Slf4jAppLogger(private val slf4jLogger: Logger) : AppLogger {
    override fun trace(msg: String) = slf4jLogger.trace(msg)
    override fun debug(msg: String) = slf4jLogger.debug(msg)
    override fun info(msg: String) = slf4jLogger.info(msg)
    override fun warn(msg: String) = slf4jLogger.warn(msg)
    override fun error(msg: String) = slf4jLogger.error(msg)
    override fun error(msg: String, t: Throwable) = slf4jLogger.error(msg, t)
}

