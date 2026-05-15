// web: REST 接口层、安全/认证、全局响应处理、OpenAPI 文档。依赖 application。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
}

dependencies {
    implementation(project(":application"))
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)

    implementation(libs.jjwt.api)
    runtimeOnly(libs.bundles.jjwt.runtime)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.kotlin.test.junit5)
}
