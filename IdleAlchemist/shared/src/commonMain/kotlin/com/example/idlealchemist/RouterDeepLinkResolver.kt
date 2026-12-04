package com.example.idlealchemist

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.example.idlealchemist.navigation.AppRoute
import kotlinx.serialization.serializer

/**
 * Turns the launcher apps' deep links into the screens to show (Assignment 4).
 *
 * - `idlealchemist://compose.deeplink/onboarding` opens the home screen (the trail). With
 *   `?sendResult=true` the home screen offers to send a result back to the launcher.
 * - `idlealchemist://compose.deeplink/about/` opens the Academy Codex, with the home screen
 *   underneath so Back returns to it.
 *
 * The onboarding path is kept even though the creation screen was removed, so existing launcher
 * apps keep working unchanged.
 *
 * @param home Builds the home screen's key; true asks it to offer sending a result back.
 */
class RouterDeepLinkResolver(private val home: (sendResult: Boolean) -> NavKey) {
    private val aboutMatcher: DeepLinkMatcher<*, *> = UriDeepLinkMatcher(
        uriPattern = DeepLinkUri("idlealchemist://compose.deeplink/about/"),
        serializer = serializer<AppRoute.AcademyCodex>()
    )

    /**
     * The screens to show for [uriString], bottom of the back stack first, or null when the link
     * isn't one of the game's.
     */
    fun resolve(uriString: String): List<NavKey>? {
        val request = DeepLinkRequest(uri = uriString)
        if (uriString.substringBefore('?').trimEnd('/') == OnboardingLink) {
            val sendResult = request.uri?.getQueryParameters("sendResult")?.firstOrNull() == "true"
            return listOf(home(sendResult))
        }
        val about = aboutMatcher.match(request)?.key as? NavKey ?: return null
        return listOf(home(false), about)
    }

    private companion object {
        const val OnboardingLink = "idlealchemist://compose.deeplink/onboarding"
    }
}
