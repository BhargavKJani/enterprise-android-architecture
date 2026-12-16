plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.compose)
}

android {
    namespace = "com.enterprise.news.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.extended)
    api(libs.androidx.compose.ui)
}
