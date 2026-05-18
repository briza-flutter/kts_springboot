package com.briza.infrastructure.log


import com.briza.common.log.AppLogger
import com.briza.common.log.AppLoggerFactory
import com.briza.common.log.LogManager
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Component

/**
 * 基础设施层日志工厂的实现并注册为 Spring Bean
 */
@Component
class Slf4jAppLoggerFactory : AppLoggerFactory, InitializingBean {

    // Spring 初始化这个 Bean 后，自动把自己装配到静态全局管理器中
    override fun afterPropertiesSet() {
        LogManager.setFactory(this)
    }

    override fun getLogger(clazz: Class<*>): AppLogger {
        return Slf4jAppLogger(LoggerFactory.getLogger(clazz))
    }
}
