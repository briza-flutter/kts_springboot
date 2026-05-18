// common: 通用工具/基础抽象,无业务依赖。可被任何层引用。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
}

dependencies {
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)
    testImplementation(libs.kotlin.test.junit5)
}
