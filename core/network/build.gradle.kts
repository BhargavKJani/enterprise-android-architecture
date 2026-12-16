plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.enterprise.news.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "NEWS_API_BASE_URL", "\"https://api.spaceflightnewsapi.net/\"")
    }
}

dependencies {
    api(libs.kotlinx.serialization.json)
    api(libs.retrofit.core)
    api(libs.okhttp.core)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.okhttp.logging)

    testImplementation(libs.okhttp.mockwebserver)
}
