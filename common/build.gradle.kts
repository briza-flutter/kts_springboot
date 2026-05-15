// common: 通用工具/基础抽象,无业务依赖。可被任何层引用。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.kotlin.reflect)

    testImplementation(libs.kotlin.test.junit5)
}
