// application: 用例编排/事务边界/事件订阅。依赖 domain,不直接接触基础设施实现。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.spring.context)
    implementation(libs.spring.boot.starter.jdbc)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.kotlin.test.junit5)
}
