package com.briza.kts_bootstrap

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["com.briza"])
class KtsBootstrapApplication

fun main(args: Array<String>) {
    runApplication<KtsBootstrapApplication>(*args)
}
