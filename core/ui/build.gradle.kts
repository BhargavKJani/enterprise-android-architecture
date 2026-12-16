plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.compose)
}

android {
    namespace = "com.enterprise.news.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)

    implementation(libs.coil.compose)
}
