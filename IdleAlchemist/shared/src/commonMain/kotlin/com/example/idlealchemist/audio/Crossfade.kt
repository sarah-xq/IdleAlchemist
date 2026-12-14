package com.example.idlealchemist.audio

import kotlinx.coroutines.delay

/** Length of a crossfade between two tracks, in milliseconds. */
private const val CrossfadeMillis = 1_000L

/** Volume changes in one crossfade: one every 40 ms. */
private const val CrossfadeSteps = 25

/**
 * Fades the old track from full to silent while the new track goes from silent to full.
 *
 * Takes about one second. Both setters take a fraction from 0 (silent) to 1 (the player's own
 * volume). A cancelled fade leaves the volumes where they stopped; the caller releases the old
 * track in a `finally`.
 */
internal suspend fun crossfade(
    setOldVolume: (Float) -> Unit,
    setNewVolume: (Float) -> Unit,
) {
    for (step in 1..CrossfadeSteps) {
        val fraction = step.toFloat() / CrossfadeSteps
        setOldVolume(1f - fraction)
        setNewVolume(fraction)
        delay(CrossfadeMillis / CrossfadeSteps)
    }
}
