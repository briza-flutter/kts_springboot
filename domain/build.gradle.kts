// domain: 领域模型/仓储接口/领域服务。仅依赖 common,不引入框架细节。
plugins {
    id("buildsrc.convention.briza.spring-boot-module")
}

dependencies {
    implementation(project(":common"))
    implementation(libs.bundles.kotlinx.coroutines)

    testImplementation(libs.kotlin.test.junit5)
}
