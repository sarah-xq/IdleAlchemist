import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

// ---------- Supabase configuration ----------
// The project URL and anon (public) key are read from IdleAlchemist/local.properties, which git
// ignores, and turned into a generated SupabaseConfig object. Leave them blank to play offline.
val supabaseProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val supabaseUrl = supabaseProperties.getProperty("supabase.url", "").trim()
val supabaseAnonKey = supabaseProperties.getProperty("supabase.anonKey", "").trim()
val generatedConfigDir = layout.buildDirectory.dir("generated/supabaseConfig/commonMain/kotlin")

val generateSupabaseConfig by tasks.registering {
    // Local copies, so the task doesn't capture the build script (configuration cache).
    val url = supabaseUrl
    val anonKey = supabaseAnonKey
    val outputDir = generatedConfigDir
    inputs.property("supabaseUrl", url)
    inputs.property("supabaseAnonKey", anonKey)
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get()
            .file("com/example/idlealchemist/cloud/SupabaseConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.example.idlealchemist.cloud
            |
            |/** Generated from local.properties by shared/build.gradle.kts. Do not edit. */
            |internal object SupabaseConfig {
            |    const val URL: String = "$url"
            |    const val ANON_KEY: String = "$anonKey"
            |}
            |""".trimMargin()
        )
    }
}

kotlin {
    jvm()
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            // Web tests run in a real (headless) Chrome via Karma: ./gradlew :shared:wasmJsBrowserTest
            testTask {
                useKarma {
                    useChromeHeadless()
                }
            }
        }
        // Required by Compose so the browser tests bundle the Skiko (graphics) runtime.
        binaries.executable()
    }
    android {
       namespace = "com.example.idlealchemist.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.androidx.activity.compose)
            // OkHttp is JVM-only, so Android and desktop get it here instead of commonMain.
            implementation("io.ktor:ktor-client-okhttp:3.6.0")
        }
        jvmMain.dependencies {
            implementation("io.ktor:ktor-client-okhttp:3.6.0")
        }
        wasmJsMain.dependencies {
            // Browser HTTP engine for ktor (used by Coil and Supabase on web).
            implementation("io.ktor:ktor-client-js:3.6.0")
        }
        commonMain {
            kotlin.srcDir(generateSupabaseConfig)
            dependencies {
                implementation("androidx.navigation3:navigation3-runtime:1.2.0")
                implementation("org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0")
                implementation("io.coil-kt.coil3:coil-compose:3.6.3")
                implementation("io.coil-kt.coil3:coil-network-ktor3:3.6.3")
                implementation("io.ktor:ktor-client-core:3.6.0")
                // Supabase: accounts (auth) and cloud saves (postgrest), same version on every platform.
                implementation(project.dependencies.platform("io.github.jan-tennert.supabase:bom:3.9.0"))
                implementation("io.github.jan-tennert.supabase:auth-kt")
                implementation("io.github.jan-tennert.supabase:postgrest-kt")
                // On-device copy of the save (already used by Supabase Auth for the session).
                implementation("com.russhwolf:multiplatform-settings-no-arg:1.3.0")
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.androidx.lifecycle.viewmodelCompose)
                implementation(libs.androidx.lifecycle.runtimeCompose)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        // Compose UI tests run on desktop only (they need the desktop renderer).
        jvmTest.dependencies {
            implementation(libs.compose.uiTest)
            implementation(compose.desktop.currentOs)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
