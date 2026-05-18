package com.briza.ruoyi.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "ruoyi.openapi")
class OpenApiProperties {
    /** 接口地址 */
    lateinit var url: String

    /** 超时时间 */
    var timeout: Int = 5000
}

