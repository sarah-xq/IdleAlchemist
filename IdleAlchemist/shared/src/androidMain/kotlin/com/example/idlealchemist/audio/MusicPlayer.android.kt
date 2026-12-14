package com.example.idlealchemist.audio

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Creates one player for the activity and releases it when the caller leaves. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidMusicPlayer(context) }
}

/** Sets both channels to [level], from 0 (silent) to 1 (full). */
private fun MediaPlayer.applyVolume(level: Float) {
    val safeLevel = level.coerceIn(0f, 1f)
    runCatching { setVolume(safeLevel, safeLevel) }
}

/**
 * Plays a track with [MediaPlayer], which needs a file rather than a byte array.
 *
 * The first play of a track copies it into the cache directory. A copy works whether or not the
 * packaged asset is compressed, which is not true of `AssetFileDescriptor`.
 *
 * A new track starts silently and fades in while the old one fades out. If the new track cannot
 * start, the old one keeps playing, so the game never falls silent by accident.
 */
private class AndroidMusicPlayer(private val context: Context) : MusicPlayer {
    private var player: MediaPlayer? = null
    private var current: MusicTrack? = null

    /** How loud the music plays, from 0 (silent) to 1 (full). */
    private var volume: Float = 0f

    override suspend fun play(track: MusicTrack) {
        if (current == track && player?.isPlaying == true) return

        val old = player
        val oldTrack = current
        player = null
        current = null

        val started = try {
            start(track)
        } catch (e: CancellationException) {
            player = old
            current = oldTrack
            throw e
        } catch (_: Throwable) {
            null
        }

        if (started == null) {
            player = old
            current = oldTrack
            return
        }

        player = started
        current = track

        try {
            crossfade(
                setOldVolume = { fraction -> old?.applyVolume(fraction * volume) },
                setNewVolume = { fraction -> started.applyVolume(fraction * volume) },
            )
        } finally {
            runCatching { old?.stop() }
            runCatching { old?.release() }
        }
    }

    override fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        // The track keeps playing at volume 0, so raising it again is instant.
        player?.applyVolume(this.volume)
    }

    override fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        current = null
    }

    /** A looping player for [track], started silent so the crossfade can raise it. */
    private suspend fun start(track: MusicTrack): MediaPlayer {
        val file = cachedFile(track)
        return MediaPlayer().apply {
            setDataSource(file.absolutePath)
            isLooping = true
            setVolume(0f, 0f)
            prepare()
            start()
        }
    }

    /** The track as a file in the cache directory, written on first use. */
    private suspend fun cachedFile(track: MusicTrack): File = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, "music_${track.fileName}")
        if (!file.exists()) {
            file.writeBytes(Res.readBytes(track.resourcePath))
        }
        file
    }
}
