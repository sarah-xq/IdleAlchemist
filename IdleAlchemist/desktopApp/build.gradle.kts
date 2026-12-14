import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.example.idlealchemist.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.idlealchemist"
            // Alpha test build 0.3.1 (installers only accept numbers); keep in step with AppVersion.kt.
            packageVersion = "0.3.1"
            macOS {
                // Mac disk images need a first number of at least 1.
                dmgPackageVersion = "1.3.1"
            }
        }
    }
}