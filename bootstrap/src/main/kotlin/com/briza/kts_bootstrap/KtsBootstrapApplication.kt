package com.briza.kts_bootstrap

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@SpringBootApplication(scanBasePackages = ["com.briza"])
@EnableCaching
class KtsBootstrapApplication

fun main(args: Array<String>) {
    runApplication<KtsBootstrapApplication>(*args)
}
