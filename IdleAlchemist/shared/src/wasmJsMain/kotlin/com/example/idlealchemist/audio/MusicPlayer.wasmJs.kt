@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.unsafeCast
import kotlinx.browser.document
import kotlinx.coroutines.CancellationException
import org.w3c.dom.HTMLAudioElement
import org.w3c.dom.events.Event

/** Creates the browser player. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer = remember { WebMusicPlayer() }

/**
 * Plays a track with an `<audio>` element that loops. The element streams the packaged file, so
 * the music never passes through Kotlin memory.
 *
 * A new track starts silent and fades in while the old one fades out. Browsers refuse sound
 * before the player touches the page, so a one-time gesture listener starts it after the first
 * tap or click.
 */
private class WebMusicPlayer : MusicPlayer {
    private var audio: HTMLAudioElement? = null
    private var current: MusicTrack? = null

    /** How loud the music plays, from 0 (silent) to 1 (full). */
    private var volume: Float = 0f

    override suspend fun play(track: MusicTrack) {
        if (current == track) return

        val old = audio
        val oldTrack = current
        audio = null
        current = null

        val started = try {
            start(track)
        } catch (e: CancellationException) {
            audio = old
            current = oldTrack
            throw e
        } catch (_: Throwable) {
            null
        }

        if (started == null) {
            audio = old
            current = oldTrack
            return
        }

        audio = started
        current = track

        try {
            crossfade(
                setOldVolume = { fraction -> old?.volume = (fraction * volume).toDouble() },
                setNewVolume = { fraction -> started.volume = (fraction * volume).toDouble() },
            )
        } finally {
            old?.pause()
        }
    }

    override fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        // The element keeps playing at volume 0, so raising it again is instant.
        audio?.volume = this.volume.toDouble()
    }

    override fun stop() {
        audio?.pause()
        audio = null
        current = null
        // Without this, the next tap would restart the element that was just stopped.
        clearGestureListener()
    }

    /** A looping element for [track], started silent so the crossfade can raise it. */
    private fun start(track: MusicTrack): HTMLAudioElement {
        val element = createAudio()
        element.src = resourceUrl(track)
        element.loop = true
        element.volume = 0.0
        element.playIgnoringRefusal()
        startOnFirstGesture(element)
        return element
    }
}

/** Makes the element that plays the music. */
private fun createAudio(): HTMLAudioElement =
    document.createElement("audio").unsafeCast()

/**
 * Starts playback and ignores a refusal.
 *
 * Browsers refuse `play()` until the player has touched the page, which rejects the returned
 * promise. [startOnFirstGesture] starts the track on that first tap, so the refusal is expected:
 * catching it here keeps it out of the page's error log.
 */
private fun HTMLAudioElement.playIgnoringRefusal() {
    @Suppress("UNCHECKED_CAST")
    (play() as? Promise<JsAny?>)?.catch { null }
}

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
    clearGestureListener()

    fun onGesture(event: Event) {
        element.playIgnoringRefusal()
        clearGestureListener()
    }

    gestureListener = ::onGesture
    document.addEventListener("pointerdown", ::onGesture)
}

/** Removes the listener waiting for the first tap or click, if one is installed. */
private fun clearGestureListener() {
    gestureListener?.let { previous -> document.removeEventListener("pointerdown", previous) }
    gestureListener = null
}
