package com.example.idlealchemist

import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.navigation.AppRoute
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Web (Kotlin/Wasm) tests for the Part B launcher -> main app cycle, on the main app's side.
 *
 * The launcher opens a deep link; on web, main.kt hands window.location.href to
 * ExternalUriHandler, whose listener asks RouterDeepLinkResolver which screens to show.
 *
 * Run with: ./gradlew :shared:wasmJsBrowserTest
 */
class LauncherDeepLinkWebTest {

    // The game's home screen is the player's trail; the creation screen no longer exists.
    private val alchemist = AlchemistProfile(
        id = "test-alchemist",
        alias = "Tester",
        elementalAffinity = "Aether",
        motto = "Testing",
        avatarUrl = "https://avatar.invalid/initial.png",
    )
    private fun home(sendResult: Boolean = false) = AppRoute.CrucibleTrail(alchemist, sendResult)
    private val resolver = RouterDeepLinkResolver { sendResult -> home(sendResult) }
    private val received = mutableListOf<String>()

    /** ExternalUriHandler is a singleton, so clear its listener and cached link between tests. */
    private fun resetHandler() {
        ExternalUriHandler.listener = { }   // consumes anything left in the cache
        ExternalUriHandler.listener = null
        received.clear()
    }

    @BeforeTest
    fun setUp() = resetHandler()

    @AfterTest
    fun tearDown() = resetHandler()

    // ---------- RouterDeepLinkResolver: the links the launcher's buttons open ----------

    @Test
    fun onboardingLinkOpensTheTrail() {
        assertEquals(
            listOf(home()),
            resolver.resolve("idlealchemist://compose.deeplink/onboarding"),
        )
    }

    @Test
    fun onboardingLinkCanAskForAResult() {
        // The launcher adds ?sendResult=true when it wants a value sent back.
        assertEquals(
            listOf(home(sendResult = true)),
            resolver.resolve("idlealchemist://compose.deeplink/onboarding?sendResult=true"),
        )
    }

    @Test
    fun aboutLinkOpensAcademyCodex() {
        val stack = resolver.resolve("idlealchemist://compose.deeplink/about/")

        assertEquals(AppRoute.AcademyCodex, stack?.last())
    }

    @Test
    fun backFromAboutGoesToTheTrail() {
        // Back from the Codex should land on the home screen.
        assertEquals(
            listOf(home(), AppRoute.AcademyCodex),
            resolver.resolve("idlealchemist://compose.deeplink/about/"),
        )
    }

    @Test
    fun unknownLinkIsIgnored() {
        assertNull(resolver.resolve("idlealchemist://compose.deeplink/not-a-screen"))
    }

    @Test
    fun linkFromAnotherAppIsIgnored() {
        assertNull(resolver.resolve("otherapp://compose.deeplink/start"))
    }

    // ---------- ExternalUriHandler: how a web link reaches the app ----------

    @Test
    fun linkIsDeliveredToListenerImmediately() {
        ExternalUriHandler.listener = { received += it }

        ExternalUriHandler.onNewUri("idlealchemist://compose.deeplink/about/")

        assertEquals(listOf("idlealchemist://compose.deeplink/about/"), received)
    }

    @Test
    fun linkArrivingOnPageLoadIsDeliveredOnceAppIsReady() {
        // On web, main.kt passes window.location.href before App() has attached its listener.
        ExternalUriHandler.onNewUri("idlealchemist://compose.deeplink/onboarding")

        ExternalUriHandler.listener = { received += it }

        assertEquals(listOf("idlealchemist://compose.deeplink/onboarding"), received)
    }

    @Test
    fun cachedLinkIsDeliveredOnlyOnce() {
        ExternalUriHandler.onNewUri("idlealchemist://compose.deeplink/onboarding")
        ExternalUriHandler.listener = { received += it }

        ExternalUriHandler.listener = { received += "again:$it" }

        assertEquals(listOf("idlealchemist://compose.deeplink/onboarding"), received)
    }

    @Test
    fun handlerAndResolverTogetherProduceTheScreen() {
        var stack: List<Any>? = null
        ExternalUriHandler.listener = { uri -> stack = resolver.resolve(uri) }

        ExternalUriHandler.onNewUri("idlealchemist://compose.deeplink/onboarding")

        assertTrue(stack == listOf(home()))
    }
}
