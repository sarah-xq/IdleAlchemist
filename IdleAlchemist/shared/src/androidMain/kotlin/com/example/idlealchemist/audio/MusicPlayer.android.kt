package com.example.idlealchemist.audio

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.idlealchemist.model.MusicTrack
import idlealchemist.shared.generated.resources.Res
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Creates one player for the activity and releases it when the caller leaves. */
@Composable
actual fun rememberMusicPlayer(): MusicPlayer {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidMusicPlayer(context) }
}

/**
 * Plays a track with [MediaPlayer], which needs a file rather than a byte array.
 *
 * The first play of a track copies it into the cache directory. A copy works whether or not the
 * packaged asset is compressed, which is not true of `AssetFileDescriptor`.
 */
private class AndroidMusicPlayer(private val context: Context) : MusicPlayer {
    private var player: MediaPlayer? = null
    private var current: MusicTrack? = null

    override suspend fun play(track: MusicTrack) {
        if (current == track && player?.isPlaying == true) return

        stop()
        runCatching {
            val file = cachedFile(track)
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                isLooping = true
                setVolume(0.6f, 0.6f)
                prepare()
                start()
            }
            current = track
        }
    }

    override fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        current = null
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
