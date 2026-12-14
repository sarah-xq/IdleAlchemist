/*
 * Main coding: William Domingue-Fraser
 */
package com.example.idlealchemist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Checks the release stage testers see in Information → Version & Storage. */
class AppVersionTest {
    @Test
    fun theBuildIsMarkedAsAnAlpha() {
        assertTrue(AppVersion.NAME.endsWith("-alpha"))
        assertEquals("0.3.1-alpha (tester round 3)", AppVersion.DISPLAY)
    }
}
