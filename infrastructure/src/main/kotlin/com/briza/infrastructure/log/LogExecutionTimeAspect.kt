package com.briza.infrastructure.log


import com.briza.common.annotation.LogExecutionTime
import com.briza.common.log.logger
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before

import org.springframework.stereotype.Component
@Aspect
@Component
class LogExecutionTimeAspect {

    @Around("@annotation(com.briza.common.annotation.LogExecutionTime)")
    fun logExecutionTime(joinPoint: ProceedingJoinPoint): Any? {
        val start = System.currentTimeMillis()

        try {
            val result = joinPoint.proceed()
            val duration = System.currentTimeMillis() - start
            val className = joinPoint.signature.declaringType.simpleName
            val methodName = joinPoint.signature.name
            logger().info("$className.$methodName executed in $duration ms")
            return result
        } catch (e: Throwable) {
            val duration = System.currentTimeMillis() - start
            val className = joinPoint.signature.declaringType.simpleName
            val methodName = joinPoint.signature.name
            logger().error("$className.$methodName failed after $duration ms", e)
            throw e
        }
    }

    @Before("@annotation(logExecutionTime)")
   fun before(joinPoint: JoinPoint, logExecutionTime: LogExecutionTime) {
       logger().info("Starting execution of ${joinPoint.signature.declaringType.simpleName}.${joinPoint.signature.name}")
   }
}
