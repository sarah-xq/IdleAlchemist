package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10
import kotlinx.coroutines.CancellationException

/** Creates the desktop player. The WAV format needs no extra decoder. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer = remember { JvmMusicPlayer() }

/**
 * Plays a track with [Clip]. Java Sound reads the packaged bytes directly, so no file is written.
 *
 * A new track starts silent and fades in while the old one fades out. A machine without a usable
 * audio device leaves the music silent instead of crashing.
 */
private class JvmMusicPlayer : MusicPlayer {
    private var clip: Clip? = null
    private var current: MusicTrack? = null

    /** How loud the music plays, from 0 (silent) to 1 (full). */
    private var volume: Float = 0f

    override suspend fun play(track: MusicTrack) {
        if (current == track && clip?.isRunning == true) return

        val old = clip
        val oldTrack = current
        clip = null
        current = null

        val started = try {
            open(track)
        } catch (e: CancellationException) {
            clip = old
            current = oldTrack
            throw e
        } catch (_: Throwable) {
            null
        }

        if (started == null) {
            clip = old
            current = oldTrack
            return
        }

        clip = started
        current = track

        try {
            crossfade(
                setOldVolume = { fraction -> old?.setGain(fraction * volume) },
                setNewVolume = { fraction -> started.setGain(fraction * volume) },
            )
        } finally {
            runCatching { old?.stop() }
            runCatching { old?.close() }
        }
    }

    override fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        // The clip keeps playing at volume 0, so raising it again is instant.
        clip?.setGain(this.volume)
    }

    override fun stop() {
        runCatching { clip?.stop() }
        runCatching { clip?.close() }
        clip = null
        current = null
    }

    /** A looping clip for [track], started silent so the crossfade can raise it. */
    private suspend fun open(track: MusicTrack): Clip {
        val bytes = Res.readBytes(track.resourcePath)
        val audio = AudioSystem.getAudioInputStream(ByteArrayInputStream(bytes))
        return AudioSystem.getClip().apply {
            open(audio)
            setGain(0f)
            loop(Clip.LOOP_CONTINUOUSLY)
        }
    }
}

/** Sets the clip's loudness: 0 is silence, 1 is full volume. */
private fun Clip.setGain(volume: Float) {
    val control = runCatching { getControl(FloatControl.Type.MASTER_GAIN) }
        .getOrNull() as? FloatControl ?: return
    val level = volume.coerceIn(0f, 1f)
    val decibels = if (level <= 0.001f) control.minimum else 20f * log10(level)
    runCatching { control.value = decibels.coerceIn(control.minimum, control.maximum) }
}
