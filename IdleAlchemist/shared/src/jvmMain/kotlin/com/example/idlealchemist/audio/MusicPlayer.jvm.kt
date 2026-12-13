package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

/** Creates the desktop player. The WAV format needs no extra decoder. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer = remember { JvmMusicPlayer() }

/**
 * Plays a track with [Clip]. Java Sound reads the packaged bytes directly, so no file is written.
 *
 * A machine without a usable audio device leaves the music silent instead of crashing.
 */
private class JvmMusicPlayer : MusicPlayer {
    private var clip: Clip? = null
    private var current: MusicTrack? = null

    override suspend fun play(track: MusicTrack) {
        if (current == track && clip?.isRunning == true) return

        stop()
        runCatching {
            val bytes = Res.readBytes(track.resourcePath)
            val audio = AudioSystem.getAudioInputStream(ByteArrayInputStream(bytes))
            val opened = AudioSystem.getClip()
            opened.open(audio)
            opened.loop(Clip.LOOP_CONTINUOUSLY)
            clip = opened
            current = track
        }
    }

    override fun stop() {
        runCatching { clip?.stop() }
        runCatching { clip?.close() }
        clip = null
        current = null
    }
}
