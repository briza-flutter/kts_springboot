// infrastructure: 仓储实现、缓存、外部服务适配。预留 Jimmer KSP 入口(默认注释,后续按需启用)。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
    // 启用 Jimmer 时取消下列两行注释,并在 settings 引入 google-ksp 插件版本
    // alias(libs.plugins.ksp)
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.starter.aop)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.data.redis)
    implementation(libs.jackson.module.kotlin)

    // ORM / 数据库
    implementation(libs.jimmer.sql.kotlin)
    runtimeOnly(libs.mysql.connector.j)
    implementation(libs.druid.spring.boot.starter)

    // Jimmer 实体代码生成,接入 KSP 后再开启
    // ksp(libs.jimmer.ksp)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.kotlin.test.junit5)
}
