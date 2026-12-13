@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import kotlin.js.unsafeCast
import kotlinx.browser.document
import org.w3c.dom.HTMLAudioElement
import org.w3c.dom.events.Event

/** Creates the browser player. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer = remember { WebMusicPlayer() }

/**
 * Plays a track with an `<audio>` element that loops. The element streams the packaged file, so
 * the music never passes through Kotlin memory.
 *
 * Browsers refuse sound before the player touches the page. The element tries to start at once,
 * and a one-time gesture listener starts it after the first tap or click.
 */
private class WebMusicPlayer : MusicPlayer {
    private var audio: HTMLAudioElement? = null
    private var current: MusicTrack? = null

    override suspend fun play(track: MusicTrack) {
        if (current == track) return

        stop()
        val element = createAudio()
        element.src = resourceUrl(track)
        element.loop = true
        element.volume = 0.6
        element.play()
        audio = element
        current = track
        startOnFirstGesture(element)
    }

    override fun stop() {
        audio?.pause()
        audio = null
        current = null
    }
}

/** Makes the element that plays the music. */
private fun createAudio(): HTMLAudioElement =
    document.createElement("audio").unsafeCast()

/**
 * The packaged file as a path next to the page. `Res.getUri` repeats the page path on web, which
 * gives a broken address when the page ends in a file name (`index.html`), so only the part from
 * `composeResources/` onwards is used.
 */
private fun resourceUrl(track: MusicTrack): String {
    val uri = Res.getUri(track.resourcePath)
    return uri.substringAfter("composeResources/", uri)
        .let { path -> "composeResources/$path" }
}

/** The listener waiting for the first tap or click, or null when none is installed. */
private var gestureListener: ((Event) -> Unit)? = null

/** Starts [element] again on the next tap or click, then removes the listener. */
private fun startOnFirstGesture(element: HTMLAudioElement) {
    if (gestureListener != null) return

    fun onGesture(event: Event) {
        element.play()
        document.removeEventListener("pointerdown", ::onGesture)
        gestureListener = null
    }

    gestureListener = ::onGesture
    document.addEventListener("pointerdown", ::onGesture)
}
