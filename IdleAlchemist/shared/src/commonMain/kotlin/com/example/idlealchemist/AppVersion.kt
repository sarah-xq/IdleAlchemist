/*
 * Main coding: William Domingue-Fraser
 */
package com.example.idlealchemist

/**
 * The release stage testers download, shown in Information → Version & Storage on every platform.
 *
 * Keep it in step with the build files when releasing a new test build:
 * - androidApp/build.gradle.kts: versionName (this name) and versionCode (the same number as [CODE]).
 * - desktopApp/build.gradle.kts: packageVersion (numbers only, so the name without "-alpha").
 */
object AppVersion {
    /** Version name: below 1.0 because the game is still in alpha testing. */
    const val NAME = "0.3.1-alpha"

    /**
     * Build number, the same as Android's versionCode. Every cloud save records it, so an older
     * copy of the game can tell that a newer one made the save and must not overwrite it.
     */
    const val CODE = 4

    /** Which tester round this build is for. */
    const val TEST_ROUND = 3

    /** What the Information screen shows. */
    const val DISPLAY = "$NAME (tester round $TEST_ROUND)"
}
