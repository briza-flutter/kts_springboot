rootProject.name = "kts_bootstrap"

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
    }
}

include(
    ":common",
    ":domain",
    ":application",
    ":infrastructure",
    ":web",
    ":bootstrap",
)
