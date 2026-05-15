// bootstrap: 唯一启动模块。汇总 web + infrastructure,打可执行 fat jar。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":web"))
    implementation(project(":infrastructure"))
    implementation(libs.spring.boot.starter.actuator)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.kotlin.test.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
}
