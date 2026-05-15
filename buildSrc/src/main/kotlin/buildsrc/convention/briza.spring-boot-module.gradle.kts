// Spring Boot 业务模块约定:在 kotlin-common 之上引入 kotlin-spring 编译器插件与 BOM 平台依赖。
// 注意:使用 Gradle 原生 platform() 而非 io.spring.dependency-management,
// 这样 BOM 的版本约束会随 project 依赖正确传递到下游模块(bootstrap → infrastructure 等)。
package buildsrc.convention

plugins {
    id("buildsrc.convention.briza.kotlin-common")
    kotlin("plugin.spring")
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:${BrizaVersions.SPRING_BOOT}"))
}
