package com.enterprise.news.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * Convention for `:feature:*` modules: an Android library with Compose and Hilt that may only
 * depend on the `core` modules, never on another feature.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("enterprise.android.library")
            pluginManager.apply("enterprise.android.compose")
            pluginManager.apply("enterprise.android.hilt")

            dependencies {
                add("implementation", project(":core:model"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:ui"))

                add("implementation", libs.findLibrary("androidx.hilt.navigation.compose").get())
                add("implementation", libs.findLibrary("androidx.lifecycle.runtime.compose").get())
                add("implementation", libs.findLibrary("androidx.lifecycle.viewmodel.compose").get())
                add("implementation", libs.findLibrary("androidx.navigation.compose").get())
                add("implementation", libs.findLibrary("kotlinx.coroutines.android").get())

                add("testImplementation", project(":core:testing"))
                add("testImplementation", libs.findLibrary("androidx.compose.ui.test.junit4").get())
                add("testImplementation", libs.findLibrary("androidx.test.core").get())
                add("testImplementation", libs.findLibrary("robolectric").get())
            }
        }
    }
}
