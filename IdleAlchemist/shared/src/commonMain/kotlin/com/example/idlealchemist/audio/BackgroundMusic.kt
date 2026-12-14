package com.example.idlealchemist.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.example.idlealchemist.model.DefaultMusicVolume
import com.example.idlealchemist.model.MusicTrack

/**
 * Plays [track] as background music, on every screen of the game, at [volume].
 *
 * The track changes when the alchemist passes a click threshold (see [MusicTrack.forClicks]).
 * The track keeps playing at volume 0, so the music comes back as soon as the volume rises.
 *
 * @param volume How loud to play, from 0 (silent) to 1 (full).
 */
@Composable
fun BackgroundMusic(
    track: MusicTrack,
    volume: Float = DefaultMusicVolume,
) {
    val player = rememberMusicPlayer()

    // The track starts at the volume the player slider shows, even if it is moved mid-fade.
    val currentVolume by rememberUpdatedState(volume)
    LaunchedEffect(player, track) {
        player.setVolume(currentVolume)
        player.play(track)
    }

    // Moving the slider changes the loudness only; the track is not restarted.
    LaunchedEffect(player, volume) {
        player.setVolume(volume)
    }

    DisposableEffect(player) {
        onDispose { player.stop() }
    }
}
