plugins {
    alias(libs.plugins.enterprise.android.feature)
}

android {
    namespace = "com.enterprise.news.feature.article"
}

dependencies {
    implementation(libs.coil.compose)
}
