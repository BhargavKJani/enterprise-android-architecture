plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.hilt)
}

android {
    namespace = "com.enterprise.news.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)
}
