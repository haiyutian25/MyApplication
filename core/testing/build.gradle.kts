import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
}

configure<LibraryExtension> {
    namespace = "com.example.myapplication.testing"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt())
    }

    defaultConfig {
        minSdk {
            version = release(libs.versions.minSdk.get().toInt())
        }
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility(libs.versions.jvmTarget.get())
        targetCompatibility(libs.versions.jvmTarget.get())
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvmTarget.get()))
    }
}

// This module is test code, so the test toolkit is exposed as an api: whatever depends on it gets
// the same versions of JUnit, coroutines-test and Turbine that the helpers here were written
// against, rather than pinning its own and drifting.
dependencies {
    api(project(":core:logger"))

    api(platform(libs.junit.bom))
    api(libs.junit.jupiter)
    api(libs.kotlinx.coroutines.test)
    api(libs.square.turbine)

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.mockk.mockk)
    testRuntimeOnly(libs.junit.platform.launcher)
}
