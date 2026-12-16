plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.enterprise.news.core.data"
}

dependencies {
    // Exposed with `api` so the app module sees every Hilt module contributed by these layers.
    api(projects.core.common)
    api(projects.core.model)
    api(projects.core.domain)
    api(projects.core.database)
    api(projects.core.network)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    testImplementation(projects.core.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
