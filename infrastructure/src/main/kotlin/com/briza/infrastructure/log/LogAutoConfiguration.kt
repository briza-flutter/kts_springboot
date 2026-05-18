package com.briza.infrastructure.log

import com.briza.common.log.AppLogger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InjectionPoint
import org.springframework.beans.factory.config.ConfigurableBeanFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Scope

@Configuration
class LogAutoConfiguration {

    /**
     * 利用 Spring 的 InjectionPoint 特性，
     * 当有类要求注入 AppLogger 时，动态获取它是从哪个类注入的（比如 GreetingUseCase），
     * 从而自动为它生成绑定该类名的 logger。
     * 必须是 PROTOTYPE 作用域，这样每次注入都是一个新的、与类名对应的实例。
     */
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    fun appLogger(injectionPoint: InjectionPoint): AppLogger {
        // member 可以获取到是哪个类的构造器或字段在要求注入
        val targetClass = injectionPoint.member.declaringClass ?: AppLogger::class.java
        return Slf4jAppLogger(LoggerFactory.getLogger(targetClass))
    }
}
