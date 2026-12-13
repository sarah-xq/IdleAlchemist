package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import com.example.idlealchemist.model.MusicTrack

/**
 * Plays the background music, one looping track at a time.
 *
 * Each platform reads the track in the form it needs: a cache file on Android, a byte stream on
 * desktop, and a URL on web. Players ignore a request for the track that already plays.
 */
interface MusicPlayer {
    /** Starts looping [track], from the beginning. */
    suspend fun play(track: MusicTrack)

    /** Stops the music. The next [play] starts the track again from the beginning. */
    fun stop()
}

/** Creates this platform's player and stops it when the caller leaves the screen. */
@Composable
expect fun rememberMusicPlayer(): MusicPlayer
