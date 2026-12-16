plugins {
    alias(libs.plugins.enterprise.android.application)
    alias(libs.plugins.enterprise.android.compose)
    alias(libs.plugins.enterprise.android.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.enterprise.news"

    defaultConfig {
        applicationId = "com.enterprise.news"
        // CI injects these; local builds fall back to 1 / 1.0.0.
        versionCode = providers.environmentVariable("VERSION_CODE").map(String::toInt).getOrElse(1)
        versionName = providers.environmentVariable("VERSION_NAME").getOrElse("1.0.0")
        testInstrumentationRunner = "com.enterprise.news.HiltTestRunner"
    }

    signingConfigs {
        create("release") {
            // Only configured when the release workflow provides a keystore. Never commit signing material.
            val keystorePath = providers.environmentVariable("KEYSTORE_PATH").orNull
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release").takeIf { it.storeFile != null }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // core:data exposes the other core modules with `api`, so Hilt sees every module in the graph.
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.feature.feed)
    implementation(projects.feature.bookmarks)
    implementation(projects.feature.article)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)

    androidTestImplementation(projects.core.testing)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
}
