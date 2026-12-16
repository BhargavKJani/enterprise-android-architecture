plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.hilt)
}

android {
    namespace = "com.enterprise.news.core.domain"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
}
