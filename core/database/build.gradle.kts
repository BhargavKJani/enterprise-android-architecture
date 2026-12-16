plugins {
    alias(libs.plugins.enterprise.android.library)
    alias(libs.plugins.enterprise.android.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.enterprise.news.core.database"
}

ksp {
    // Exported schemas are committed so every migration can be verified against them.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    api(libs.androidx.room.runtime)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
