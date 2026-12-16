plugins {
    alias(libs.plugins.enterprise.android.library)
}

android {
    namespace = "com.enterprise.news.core.testing"
}

dependencies {
    api(projects.core.model)
    api(projects.core.domain)
    api(projects.core.network)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
