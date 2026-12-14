package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.example.idlealchemist.model.MusicTrack

/**
 * Plays [track] as background music, on every screen of the game.
 *
 * The track changes when the alchemist passes a click threshold (see [MusicTrack.forClicks]).
 * With [muted] true the music stops, and it starts again from the top when [muted] turns false.
 */
@Composable
fun BackgroundMusic(
    track: MusicTrack,
    muted: Boolean = false,
) {
    val player = rememberMusicPlayer()

    LaunchedEffect(player, track, muted) {
        if (muted) player.stop() else player.play(track)
    }

    DisposableEffect(player) {
        onDispose { player.stop() }
    }
}
