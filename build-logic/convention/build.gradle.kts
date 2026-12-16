import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.enterprise.news.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.enterprise.android.application.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.enterprise.android.library.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.enterprise.android.compose.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.enterprise.android.feature.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.AndroidFeatureConventionPlugin"
        }
        register("androidHilt") {
            id = libs.plugins.enterprise.android.hilt.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.AndroidHiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = libs.plugins.enterprise.jvm.library.get().pluginId
            implementationClass = "com.enterprise.news.buildlogic.JvmLibraryConventionPlugin"
        }
    }
}
